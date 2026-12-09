package br.senai.datalens.service;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import br.senai.datalens.dto.CarteiraAnaliseDTO;
import br.senai.datalens.dto.ClientePadronizadoDTO;
import br.senai.datalens.dto.ClienteRequestDTO;
import br.senai.datalens.dto.ResultadoProcessamentoDTO;

// Cliente HTTP do serviço Python: processa planilhas e calcula as estatísticas da carteira.
// Erros: sem conexão ou timeout = 503; 4xx = 400 com a mensagem do Python; 5xx ou resposta ilegível = 502.
@Component
public class ProcessamentoClient {

	// conectar é rápido; a leitura espera mais porque o Render free pode estar acordando o serviço
	static final Duration TIMEOUT_CONEXAO = Duration.ofSeconds(10);
	static final Duration TIMEOUT_LEITURA = Duration.ofSeconds(90);

	static final String INDISPONIVEL = "O serviço de processamento está indisponível. Tente novamente em instantes.";
	static final String RECUSADO = "O serviço de processamento recusou os dados enviados.";

	private final RestClient http;

	@Autowired
	public ProcessamentoClient(@Value("${processamento.url}") String url) {
		this(RestClient.builder().baseUrl(url).requestFactory(fabricaComTimeout()));
	}

	// usado pelos testes, que trocam o transporte HTTP por um servidor simulado
	ProcessamentoClient(RestClient.Builder builder) {
		this.http = builder.build();
	}

	// POST /processar com o arquivo no campo "arquivo".
	// 422 do Python traz o formato normal (valido: false + problemas) e vira resultado comum
	public ResultadoProcessamentoDTO processar(MultipartFile arquivo) {
		MultiValueMap<String, Object> corpo = new LinkedMultiValueMap<>();
		corpo.add("arquivo", arquivo.getResource());
		return chamar("Erro ao processar a planilha.", () -> {
			try {
				return http.post()
						.uri("/processar")
						.contentType(MediaType.MULTIPART_FORM_DATA)
						.body(corpo)
						.retrieve()
						.body(ResultadoProcessamentoDTO.class);
			} catch (HttpClientErrorException erro) {
				ResultadoProcessamentoDTO resultado = erro.getStatusCode().value() == 422 ? lerResultado(erro) : null;
				if (resultado == null) {
					throw erro; // outro 4xx, ou 422 fora do formato (ex.: validação do próprio FastAPI)
				}
				return resultado;
			}
		});
	}

	// POST /analisar com a carteira em JSON; devolve os cálculos estatísticos como o Python montou
	public Map<String, Object> analisar(CarteiraAnaliseDTO carteira) {
		return chamar("Erro ao calcular as análises da carteira.", () -> http.post()
				.uri("/analisar")
				.contentType(MediaType.APPLICATION_JSON)
				.body(carteira)
				.retrieve()
				.body(new ParameterizedTypeReference<Map<String, Object>>() {
				}));
	}

	// POST /padronizar-cliente: aplica ao cadastro manual as mesmas regras do upload (segmento, faturamento, nível)
	public ClientePadronizadoDTO padronizarCliente(ClienteRequestDTO dados) {
		Map<String, String> corpo = Map.of("nome", dados.nome(), "segmento", dados.segmento(),
				"faturamento", dados.faturamento());
		return chamar("Erro ao padronizar os dados do cliente.", () -> http.post()
				.uri("/padronizar-cliente")
				.contentType(MediaType.APPLICATION_JSON)
				.body(corpo)
				.retrieve()
				.body(ClientePadronizadoDTO.class));
	}

	// executa a chamada e traduz cada tipo de falha num erro com status e mensagem próprios
	private <T> T chamar(String erroProcessamento, Supplier<T> chamada) {
		T resposta;
		try {
			resposta = chamada.get();
		} catch (ResourceAccessException erro) {
			// sem conexão, DNS, timeout de conexão ou de leitura
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, INDISPONIVEL, erro);
		} catch (HttpClientErrorException erro) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagemDoPython(erro), erro);
		} catch (RestClientException erro) {
			// 5xx do Python ou JSON que não dá para ler
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, erroProcessamento, erro);
		}
		if (resposta == null) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, erroProcessamento);
		}
		return resposta;
	}

	private static SimpleClientHttpRequestFactory fabricaComTimeout() {
		SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
		fabrica.setConnectTimeout(TIMEOUT_CONEXAO);
		fabrica.setReadTimeout(TIMEOUT_LEITURA);
		return fabrica;
	}

	// corpo do 422 no formato do contrato; null se não estiver nesse formato
	private static ResultadoProcessamentoDTO lerResultado(HttpClientErrorException erro) {
		try {
			ResultadoProcessamentoDTO resultado = erro.getResponseBodyAs(ResultadoProcessamentoDTO.class);
			boolean noFormato = resultado != null && resultado.problemas() != null && !resultado.problemas().isEmpty()
					&& resultado.registros() != null && resultado.insights() != null;
			return noFormato ? resultado : null;
		} catch (RuntimeException corpoIlegivel) {
			return null;
		}
	}

	// mensagem do Python num 4xx: primeiro problema da lista ou "detail" de texto do FastAPI; senão, uma padrão
	@SuppressWarnings("unchecked")
	private static String mensagemDoPython(HttpClientErrorException erro) {
		try {
			Map<String, Object> corpo = erro.getResponseBodyAs(Map.class);
			if (corpo != null && corpo.get("problemas") instanceof List<?> problemas && !problemas.isEmpty()
					&& problemas.get(0) instanceof Map<?, ?> problema && problema.get("mensagem") instanceof String texto) {
				return texto;
			}
			if (corpo != null && corpo.get("detail") instanceof String detalhe && !detalhe.isBlank()) {
				return detalhe;
			}
		} catch (RuntimeException corpoIlegivel) {
			// corpo vazio ou que não é JSON: usa a mensagem padrão
		}
		return RECUSADO;
	}

}
