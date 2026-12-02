package br.senai.datalens.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import br.senai.datalens.dto.ConsultorDTO;
import br.senai.datalens.service.CarteiraService;

// Listagem de consultores (as rotas de clientes ficam no ClienteController)
@RestController
public class CarteiraController {

	private final CarteiraService carteira;

	public CarteiraController(CarteiraService carteira) {
		this.carteira = carteira;
	}

	// GET /consultores
	@GetMapping("/consultores")
	public List<ConsultorDTO> consultores() {
		return carteira.listarConsultores();
	}

}
