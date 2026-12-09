package br.senai.datalens.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

import br.senai.datalens.model.Consultor;
import br.senai.datalens.repository.ConsultorRepository;

// Regras de acesso de ponta a ponta: login público, demais rotas só com token válido
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SegurancaConfigTest {

	private static final String LOGIN_VALIDO = """
			{"email": "teste@exemplo.com", "senha": "senha-teste"}""";

	@Autowired
	private MockMvc mvc;
	@Autowired
	private ConsultorRepository consultores;

	// cria o consultor usado no login (desfeito ao fim de cada teste pelo @Transactional)
	@BeforeEach
	void criarConsultor() {
		Consultor consultor = new Consultor();
		consultor.setNome("Teste");
		consultor.setEmail("teste@exemplo.com");
		consultor.setSenha("senha-teste");
		consultores.save(consultor);
	}

	@Test
	void loginValidoDevolveToken() throws Exception {
		mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(LOGIN_VALIDO))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").isNotEmpty())
				.andExpect(jsonPath("$.nome").value("Teste"));
	}

	@Test
	void loginInvalidoDa401ComMensagem() throws Exception {
		mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\": \"teste@exemplo.com\", \"senha\": \"errada\"}"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.mensagem").value("Email ou senha inválidos."));
	}

	@Test
	void loginNaoDiferenciaMaiusculasNoEmail() throws Exception {
		Consultor ana = new Consultor();
		ana.setNome("Ana Souza");
		ana.setEmail("ana.souza@exemplo.com");
		ana.setSenha("datalens123");
		consultores.save(ana);

		mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\": \"Ana.Souza@exemplo.com\", \"senha\": \"datalens123\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").isNotEmpty())
				.andExpect(jsonPath("$.nome").value("Ana Souza"));
	}

	@Test
	void cadastroEPublicoEPermiteLogarComANovaConta() throws Exception {
		mvc.perform(post("/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
				.content("{\"nome\": \"Nova\", \"email\": \"nova@exemplo.com\", \"senha\": \"senha-nova\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.email").value("nova@exemplo.com"));
		mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\": \"nova@exemplo.com\", \"senha\": \"senha-nova\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").isNotEmpty());
	}

	@Test
	void cadastroComEmailRepetidoDa409() throws Exception {
		mvc.perform(post("/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
				.content("{\"nome\": \"Outro\", \"email\": \"teste@exemplo.com\", \"senha\": \"senha-outra\"}"))
				.andExpect(status().isConflict());
	}

	@Test
	void saudeEPublicaSemToken() throws Exception {
		mvc.perform(get("/saude"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("ok"))
				.andExpect(jsonPath("$.servico").value("datalens-api"));
	}

	@Test
	void soOGetDaSaudeEPublico() throws Exception {
		mvc.perform(post("/saude")).andExpect(status().isUnauthorized());
	}

	@Test
	void rotaProtegidaSemTokenDa401() throws Exception {
		mvc.perform(get("/qualquer-rota")).andExpect(status().isUnauthorized());
	}

	@Test
	void tokenValidoLiberaAcesso() throws Exception {
		String resposta = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(LOGIN_VALIDO))
				.andReturn().getResponse().getContentAsString();
		String token = JsonPath.read(resposta, "$.token");

		// passa da segurança e chega no Spring, que responde 404 porque a rota não existe
		mvc.perform(get("/qualquer-rota").header("Authorization", "Bearer " + token))
				.andExpect(status().isNotFound());
	}

	@Test
	void tokenFalsoDa401() throws Exception {
		mvc.perform(get("/qualquer-rota").header("Authorization", "Bearer token.falso.qualquer"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void corsLiberaSoAOrigemConfigurada() throws Exception {
		mvc.perform(options("/clientes").header("Origin", "http://localhost:5173")
				.header("Access-Control-Request-Method", "DELETE"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
		mvc.perform(options("/clientes").header("Origin", "https://site-desconhecido.com")
				.header("Access-Control-Request-Method", "GET"))
				.andExpect(status().isForbidden());
	}

}
