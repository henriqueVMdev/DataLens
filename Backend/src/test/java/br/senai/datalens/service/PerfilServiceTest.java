package br.senai.datalens.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import br.senai.datalens.dto.AtualizarPerfilDTO;
import br.senai.datalens.model.Consultor;
import br.senai.datalens.repository.ConsultorRepository;

// Perfil: troca de nome e de senha (exige a atual, mínimo de 8 caracteres e limite de 72 bytes do BCrypt)
class PerfilServiceTest {

	private final ConsultorRepository consultores = mock(ConsultorRepository.class);
	private final PerfilService perfil = new PerfilService(consultores);
	private final Consultor ana = new Consultor();

	@BeforeEach
	void cadastrarAna() {
		ana.setNome("Ana");
		ana.setSenha("senha-antiga");
		when(consultores.findById(7)).thenReturn(Optional.of(ana));
	}

	@Test
	void atualizaNomeComTrimSemMexerNaSenha() {
		assertThat(perfil.atualizar(7, new AtualizarPerfilDTO("  Ana Souza ", null, null)).nome()).isEqualTo("Ana Souza");
		assertThat(ana.autenticar("senha-antiga")).isTrue();
	}

	@Test
	void trocaSenhaComSenhaAtualCorreta() {
		perfil.atualizar(7, new AtualizarPerfilDTO("Ana", "senha-antiga", "senha-nova-123"));

		assertThat(ana.autenticar("senha-nova-123")).isTrue();
		assertThat(ana.autenticar("senha-antiga")).isFalse();
	}

	@Test
	void senhaAtualErradaNaoTrocaSenha() {
		assertErro(new AtualizarPerfilDTO("Ana", "errada", "senha-nova-123"), "A senha atual não confere.");
		assertThat(ana.autenticar("senha-antiga")).isTrue();
	}

	@Test
	void novaSenhaSemSenhaAtualDa400() {
		assertErro(new AtualizarPerfilDTO("Ana", " ", "senha-nova-123"), "Informe a senha atual para definir uma nova senha.");
	}

	@Test
	void senhaAtualSemNovaSenhaDa400() {
		assertErro(new AtualizarPerfilDTO("Ana", "senha-antiga", null), "Informe também a nova senha.");
	}

	@Test
	void novaSenhaCurtaDa400() {
		assertErro(new AtualizarPerfilDTO("Ana", "senha-antiga", "1234567"), "A nova senha deve ter pelo menos 8 caracteres.");
	}

	@Test
	void novaSenhaAcimaDe72BytesDa400() {
		// 37 "ç" = 74 bytes em UTF-8, mesmo com só 37 caracteres
		assertErro(new AtualizarPerfilDTO("Ana", "senha-antiga", "ç".repeat(37)), "A nova senha excede o limite permitido de 72 bytes.");
	}

	@Test
	void consultorInexistenteDa404() {
		assertThatThrownBy(() -> perfil.obter(99))
				.isInstanceOf(ResponseStatusException.class)
				.satisfies(erro -> assertThat(((ResponseStatusException) erro).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
	}

	// confere que deu 400 com a mensagem esperada
	private void assertErro(AtualizarPerfilDTO dados, String mensagem) {
		assertThatThrownBy(() -> perfil.atualizar(7, dados))
				.isInstanceOf(ResponseStatusException.class)
				.satisfies(erro -> {
					ResponseStatusException status = (ResponseStatusException) erro;
					assertThat(status.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
					assertThat(status.getReason()).isEqualTo(mensagem);
				});
	}

}
