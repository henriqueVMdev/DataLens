package br.senai.datalens.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.senai.datalens.dto.AtualizarPerfilDTO;
import br.senai.datalens.dto.PerfilDTO;
import br.senai.datalens.service.PerfilService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/perfil")
public class PerfilController {

	private final PerfilService perfil;

	public PerfilController(PerfilService perfil) {
		this.perfil = perfil;
	}

	@GetMapping
	public PerfilDTO obter(@AuthenticationPrincipal Jwt token) {
		return perfil.obter(Integer.valueOf(token.getSubject()));
	}

	@PutMapping
	public PerfilDTO atualizar(@Valid @RequestBody AtualizarPerfilDTO dados, @AuthenticationPrincipal Jwt token) {
		return perfil.atualizar(Integer.valueOf(token.getSubject()), dados);
	}

}
