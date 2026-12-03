package br.senai.datalens.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import br.senai.datalens.dto.ConsultorDTO;
import br.senai.datalens.dto.ConsultorRequestDTO;
import br.senai.datalens.service.CarteiraService;
import br.senai.datalens.service.ConsultorCadastroService;
import jakarta.validation.Valid;

// Listagem de consultores (as rotas de clientes ficam no ClienteController)
@RestController
public class CarteiraController {

	private final CarteiraService carteira;
	private final ConsultorCadastroService cadastro;

	public CarteiraController(CarteiraService carteira, ConsultorCadastroService cadastro) {
		this.carteira = carteira;
		this.cadastro = cadastro;
	}

	// GET /consultores
	@GetMapping("/consultores")
	public List<ConsultorDTO> consultores() {
		return carteira.listarConsultores();
	}

	// POST /consultores: cria um consultor; a rota exige JWT pela configuraÃ§Ã£o de seguranÃ§a da API.
	@PostMapping("/consultores")
	public ResponseEntity<ConsultorDTO> cadastrar(@Valid @RequestBody ConsultorRequestDTO dados) {
		return ResponseEntity.status(HttpStatus.CREATED).body(cadastro.cadastrar(dados));
	}

}
