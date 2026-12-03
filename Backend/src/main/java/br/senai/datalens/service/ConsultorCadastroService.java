package br.senai.datalens.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.senai.datalens.dto.ConsultorDTO;
import br.senai.datalens.dto.ConsultorRequestDTO;
import br.senai.datalens.model.Consultor;
import br.senai.datalens.repository.ConsultorRepository;

@Service
public class ConsultorCadastroService {

	private final ConsultorRepository consultores;

	public ConsultorCadastroService(ConsultorRepository consultores) {
		this.consultores = consultores;
	}

	@Transactional
	public ConsultorDTO cadastrar(ConsultorRequestDTO dados) {
		String email = dados.email().trim().toLowerCase(Locale.ROOT);
		if (consultores.existsByEmailIgnoreCase(email)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um consultor cadastrado com esse email.");
		}
		if (dados.senha().getBytes(StandardCharsets.UTF_8).length > 72) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A senha não pode exceder 72 bytes.");
		}

		Consultor consultor = new Consultor();
		consultor.setNome(dados.nome().trim());
		consultor.setEmail(email);
		consultor.setSenha(dados.senha());
		consultor.setArea(dados.area() == null || dados.area().isBlank() ? null : dados.area().trim());
		consultor.setMeta(dados.meta());

		return ConsultorDTO.de(consultores.save(consultor));
	}
}
