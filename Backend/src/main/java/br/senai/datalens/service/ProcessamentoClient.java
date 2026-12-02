package br.senai.datalens.service;

import java.util.Map;
import java.util.function.Supplier;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import br.senai.datalens.dto.CarteiraAnaliseDTO;
import br.senai.datalens.dto.ClientePadronizadoDTO;
import br.senai.datalens.dto.ClienteRequestDTO;
import br.senai.datalens.dto.ResultadoProcessamentoDTO;

// Cliente HTTP do serviço Python: processa planilhas e calcula as estatísticas da carteira
@Component
public class ProcessamentoClient {

	private final RestClient http;

	public ProcessamentoClient(@Value("${processamento.url}") String url) {
		this.http = RestClient.create(url);
	}

	// POST /processar com o arquivo no campo "arquivo"
	public ResultadoProcessamentoDTO processar(MultipartFile arquivo) {
		MultiValueMap<String, Object> corpo = new LinkedMultiValueMap<>();
		corpo.add("arquivo", arquivo.getResource());
		return chamar(() -> http.post()
				.uri("/processar")
				.contentType(MediaType.MULTIPART_FORM_DATA)
				.body(corpo)
				.retrieve()
				.body(ResultadoProcessamentoDTO.class));
	}

	// POST /analisar com a carteira em JSON; devolve os cálculos estatísticos como o Python montou
	public Map<String, Object> analisar(CarteiraAnaliseDTO carteira) {
		return chamar(() -> http.post()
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
		return chamar(() -> http.post()
				.uri("/padronizar-cliente")
				.contentType(MediaType.APPLICATION_JSON)
				.body(corpo)
				.retrieve()
				.body(ClientePadronizadoDTO.class));
	}

	// executa a chamada; serviço fora do ar ou com erro = 503
	private <T> T chamar(Supplier<T> chamada) {
		try {
			return chamada.get();
		} catch (RestClientException erro) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
					"O serviço de processamento está indisponível. Tente novamente em instantes.", erro);
		}
	}

}
