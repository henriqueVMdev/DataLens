package br.senai.datalens.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import br.senai.datalens.repository.ConsultorRepository;

// Com CADASTRO_HABILITADO=false, o cadastro público responde 403 e não cria a conta
@SpringBootTest(properties = "datalens.cadastro.habilitado=false")
@AutoConfigureMockMvc
@Transactional
class CadastroDesativadoTest {

	@Autowired
	private MockMvc mvc;
	@Autowired
	private ConsultorRepository consultores;

	@Test
	void cadastroDesativadoDa403ENaoCriaConta() throws Exception {
		mvc.perform(post("/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
				.content("{\"nome\": \"Nova\", \"email\": \"nova@exemplo.com\", \"senha\": \"senha-nova\"}"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.mensagem").value("Cadastro temporariamente desativado"));

		assertThat(consultores.existsByEmailIgnoreCase("nova@exemplo.com")).isFalse();
	}

}
