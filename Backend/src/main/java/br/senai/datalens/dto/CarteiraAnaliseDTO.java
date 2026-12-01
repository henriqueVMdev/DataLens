package br.senai.datalens.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import br.senai.datalens.model.Cliente;
import br.senai.datalens.model.Contrato;

// Contrato Java -> Python: carteira lida do banco e enviada para POST /analisar
public record CarteiraAnaliseDTO(List<ClienteAnalise> clientes) {

	// só o que os cálculos usam; faturamento nulo e contrato sem data seguem nulos (o Python reporta)
	public record ClienteAnalise(String nome, String segmento, Character nivel, BigDecimal faturamento,
			List<ContratoAnalise> contratos) {
	}

	public record ContratoAnalise(String servico, LocalDate dataInicio) {
	}

	// monta a carteira a partir das entidades (com contratos e serviços já carregados)
	public static CarteiraAnaliseDTO de(List<Cliente> clientes) {
		return new CarteiraAnaliseDTO(clientes.stream().map(CarteiraAnaliseDTO::cliente).toList());
	}

	private static ClienteAnalise cliente(Cliente cliente) {
		return new ClienteAnalise(cliente.getNome(), cliente.getSegmento(), cliente.getNivel(),
				cliente.getFaturamento(), cliente.getContratos().stream().map(CarteiraAnaliseDTO::contrato).toList());
	}

	private static ContratoAnalise contrato(Contrato contrato) {
		return new ContratoAnalise(contrato.getServico().getNome(), contrato.getDataInicio());
	}

}
