package br.senai.datalens.service;

import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.senai.datalens.dto.AtualizarPerfilDTO;
import br.senai.datalens.dto.PerfilDTO;
import br.senai.datalens.model.Consultor;
import br.senai.datalens.repository.ConsultorRepository;

@Service
public class PerfilService {

	private static final int MIN_SENHA = 8;
	private static final int MAX_SENHA_BYTES_BCRYPT = 72;

	private final ConsultorRepository consultores;

	public PerfilService(ConsultorRepository consultores) {
		this.consultores = consultores;
	}

	@Transactional(readOnly = true)
	public PerfilDTO obter(Integer idConsultor) {
		return dto(buscar(idConsultor));
	}

	@Transactional
	public PerfilDTO atualizar(Integer idConsultor, AtualizarPerfilDTO dados) {
		Consultor consultor = buscar(idConsultor);
		boolean trocarSenha = dados.novaSenha() != null && !dados.novaSenha().isBlank();

		if (trocarSenha) {
			if (dados.senhaAtual() == null || dados.senhaAtual().isBlank()) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe a senha atual para definir uma nova senha.");
			}
			if (!consultor.autenticar(dados.senhaAtual())) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A senha atual não confere.");
			}
			validarNovaSenha(dados.novaSenha());
			consultor.setSenha(dados.novaSenha());
		} else if (dados.senhaAtual() != null && !dados.senhaAtual().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe também a nova senha.");
		}

		consultor.setNome(dados.nome().trim());
		return dto(consultor);
	}

	private Consultor buscar(Integer idConsultor) {
		return consultores.findById(idConsultor)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consultor não encontrado."));
	}

	private static void validarNovaSenha(String senha) {
		int bytes = senha.getBytes(StandardCharsets.UTF_8).length;
		if (senha.length() < MIN_SENHA) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A nova senha deve ter pelo menos 8 caracteres.");
		}
		if (bytes > MAX_SENHA_BYTES_BCRYPT) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A nova senha excede o limite permitido de 72 bytes.");
		}
	}

	private static PerfilDTO dto(Consultor consultor) {
		return new PerfilDTO(consultor.getIdConsultor(), consultor.getNome(), consultor.getEmail(), consultor.getArea());
	}
}
