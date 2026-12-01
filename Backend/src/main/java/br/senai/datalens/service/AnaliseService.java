package br.senai.datalens.service;

import java.util.Map;

import org.springframework.stereotype.Service;

import br.senai.datalens.dto.CarteiraAnaliseDTO;
import br.senai.datalens.repository.ClienteRepository;

// Análise estatística da carteira: o Java lê os dados do banco e o Python faz os cálculos
@Service
public class AnaliseService {

	private final ClienteRepository clientes;
	private final ProcessamentoClient processamento;

	public AnaliseService(ClienteRepository clientes, ProcessamentoClient processamento) {
		this.clientes = clientes;
		this.processamento = processamento;
	}

	// idConsultor nulo = carteira inteira; a resposta do Python é repassada como veio
	public Map<String, Object> analisar(Integer idConsultor) {
		return processamento.analisar(CarteiraAnaliseDTO.de(clientes.listarComContratos(idConsultor)));
	}

}
