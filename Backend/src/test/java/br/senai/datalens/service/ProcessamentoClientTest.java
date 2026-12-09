package br.senai.datalens.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.net.SocketTimeoutException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import br.senai.datalens.dto.ResultadoProcessamentoDTO;

// Respostas do Python: 422 vira resultado comum, outro 4xx vira 400, 5xx ou JSON ilegível vira 502, sem conexão vira 503
class ProcessamentoClientTest {

	private static final MockMultipartFile ARQUIVO = new MockMultipartFile("arquivo", "carteira.xlsx",
			"application/octet-stream", new byte[] { 1, 2, 3 });

	private MockRestServiceServer python;
	private ProcessamentoClient cliente;

	@BeforeEach
	void montar() {
		RestClient.Builder builder = RestClient.builder().baseUrl("http://python");
		python = MockRestServiceServer.bindTo(builder).build();
		cliente = new ProcessamentoClient(builder);
	}

	@Test
	void erro422ComProblemasViraResultadoComum() {
		python.expect(requestTo("http://python/processar")).andRespond(withStatus(HttpStatus.valueOf(422))
				.contentType(MediaType.APPLICATION_JSON)
				.body("""
						{"valido": false, "registrosLidos": 0, "registros": [], "insights": [],
						 "problemas": [{"linha": null, "campo": "arquivo", "mensagem": "Valor em formato inesperado.",
						                "valorOriginal": null, "valorSugerido": null}]}"""));

		ResultadoProcessamentoDTO resultado = cliente.processar(ARQUIVO);

		assertThat(resultado.valido()).isFalse();
		assertThat(resultado.problemas()).singleElement()
				.satisfies(problema -> assertThat(problema.mensagem()).isEqualTo("Valor em formato inesperado."));
		python.verify();
	}

	@Test
	void outro4xxViraErroDeValidacaoComAMensagemDoPython() {
		python.expect(requestTo("http://python/processar")).andRespond(withStatus(HttpStatus.BAD_REQUEST)
				.contentType(MediaType.APPLICATION_JSON)
				.body("{\"detail\": \"Arquivo grande demais.\"}"));

		assertErro(() -> cliente.processar(ARQUIVO), HttpStatus.BAD_REQUEST, "Arquivo grande demais.");
	}

	@Test
	void erro422ForaDoFormatoTambemViraErroDeValidacao() {
		// validação do próprio FastAPI: "detail" é uma lista, sem "problemas"
		python.expect(requestTo("http://python/processar")).andRespond(withStatus(HttpStatus.valueOf(422))
				.contentType(MediaType.APPLICATION_JSON)
				.body("{\"detail\": [{\"type\": \"missing\", \"loc\": [\"body\", \"arquivo\"]}]}"));

		assertErro(() -> cliente.processar(ARQUIVO), HttpStatus.BAD_REQUEST, ProcessamentoClient.RECUSADO);
	}

	@Test
	void erro5xxViraErroAoProcessarENao503() {
		python.expect(requestTo("http://python/processar")).andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

		assertErro(() -> cliente.processar(ARQUIVO), HttpStatus.BAD_GATEWAY, "Erro ao processar a planilha.");
	}

	@Test
	void jsonInvalidoViraErroAoProcessar() {
		python.expect(requestTo("http://python/processar"))
				.andRespond(withSuccess("isto não é json", MediaType.APPLICATION_JSON));

		assertErro(() -> cliente.processar(ARQUIVO), HttpStatus.BAD_GATEWAY, "Erro ao processar a planilha.");
	}

	@Test
	void timeoutOuSemConexaoContinua503() {
		python.expect(requestTo("http://python/processar"))
				.andRespond(withException(new SocketTimeoutException("Read timed out")));

		assertErro(() -> cliente.processar(ARQUIVO), HttpStatus.SERVICE_UNAVAILABLE, ProcessamentoClient.INDISPONIVEL);
	}

	@Test
	void timeoutsConfigurados() {
		assertThat(ProcessamentoClient.TIMEOUT_CONEXAO).hasSeconds(10);
		assertThat(ProcessamentoClient.TIMEOUT_LEITURA).hasSeconds(90);
	}

	private void assertErro(Runnable chamada, HttpStatus status, String mensagem) {
		assertThatThrownBy(chamada::run)
				.isInstanceOfSatisfying(ResponseStatusException.class, erro -> {
					assertThat(erro.getStatusCode()).isEqualTo(status);
					assertThat(erro.getReason()).isEqualTo(mensagem);
				});
		python.verify();
	}

}
