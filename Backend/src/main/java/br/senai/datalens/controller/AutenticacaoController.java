package br.senai.datalens.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import br.senai.datalens.dto.ConsultorDTO;
import br.senai.datalens.dto.ConsultorRequestDTO;
import br.senai.datalens.dto.LoginDTO;
import br.senai.datalens.dto.TokenDTO;
import br.senai.datalens.service.AutenticacaoService;
import br.senai.datalens.service.ConsultorCadastroService;
import jakarta.validation.Valid;

// Endpoints públicos de login e de criação de conta do consultor
@RestController
@RequestMapping("/auth")
public class AutenticacaoController {

	static final String CADASTRO_DESATIVADO = "Cadastro temporariamente desativado";

	private final AutenticacaoService autenticacao;
	private final ConsultorCadastroService cadastro;
	private final boolean cadastroHabilitado;

	public AutenticacaoController(AutenticacaoService autenticacao, ConsultorCadastroService cadastro,
			@Value("${datalens.cadastro.habilitado:true}") boolean cadastroHabilitado) {
		this.autenticacao = autenticacao;
		this.cadastro = cadastro;
		this.cadastroHabilitado = cadastroHabilitado;
	}

	// POST /auth/login {email, senha} -> {token, idConsultor, nome}
	@PostMapping("/login")
	public TokenDTO login(@Valid @RequestBody LoginDTO login) {
		return autenticacao.login(login);
	}

	// POST /auth/cadastro {nome, email, senha, area?, meta?} -> 201 (409 email repetido); depois o front faz o login.
	// Com CADASTRO_HABILITADO=false responde 403 (a flag não afeta o POST /consultores, que exige token)
	@PostMapping("/cadastro")
	public ResponseEntity<ConsultorDTO> cadastrar(@Valid @RequestBody ConsultorRequestDTO dados) {
		if (!cadastroHabilitado) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, CADASTRO_DESATIVADO);
		}
		return ResponseEntity.status(HttpStatus.CREATED).body(cadastro.cadastrar(dados));
	}

}
