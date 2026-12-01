package br.senai.datalens.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.senai.datalens.service.AnaliseService;

// Estatísticas da carteira (tela de Análises)
@RestController
@RequestMapping("/analises")
public class AnaliseController {

	private final AnaliseService analise;

	public AnaliseController(AnaliseService analise) {
		this.analise = analise;
	}

	// GET /analises?consultor=ID (filtro opcional)
	@GetMapping
	public Map<String, Object> analisar(@RequestParam(name = "consultor", required = false) Integer idConsultor) {
		return analise.analisar(idConsultor);
	}

}
