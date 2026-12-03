package br.senai.datalens.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Endpoint público de saúde: o Render usa para saber se a API subiu, e a equipe para "acordar" o serviço antes da demo
@RestController
@RequestMapping("/saude")
public class SaudeController {

	// GET /saude -> {"status": "ok", "servico": "datalens-api"}; não consulta banco nem Python, só confirma que a API responde
	@GetMapping
	public Map<String, String> saude() {
		return Map.of("status", "ok", "servico", "datalens-api");
	}

}
