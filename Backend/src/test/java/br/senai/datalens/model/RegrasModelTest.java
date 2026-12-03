package br.senai.datalens.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

// Regras de negócio que ficam nas próprias entidades
class RegrasModelTest {

	// status do cliente: risco vence oportunidade; sem insight = ativo
	@Test
	void statusPriorizaRisco() {
		Cliente cliente = new Cliente();
		assertEquals("ativo", cliente.status());

		cliente.getInsights().add(insight("oportunidade"));
		assertEquals("oportunidade", cliente.status());

		cliente.getInsights().add(insight("RISCO"));
		assertEquals("risco", cliente.status());
	}

	// ticket médio = faturamento médio dos clientes da carteira; cliente sem faturamento fica de fora
	@Test
	void ticketMedioEOFaturamentoMedioDaCarteira() {
		Consultor consultor = new Consultor();
		for (String faturamento : new String[] { "100000", "50000", null }) {
			Cliente cliente = new Cliente();
			cliente.setFaturamento(faturamento == null ? null : new BigDecimal(faturamento));
			consultor.getCarteira().add(cliente);
		}

		assertEquals(new BigDecimal("75000.00"), consultor.ticketMedio());
	}

	// a meta considera só contratos ativos
	@Test
	void situacaoMetaUsaContratosAtivos() {
		Consultor consultor = new Consultor();
		Cliente cliente = new Cliente();
		consultor.getCarteira().add(cliente);
		cliente.getContratos().add(contrato("600", "ATIVO"));
		cliente.getContratos().add(contrato("400", "ATIVO"));
		cliente.getContratos().add(contrato("9999", "CANCELADO"));

		assertEquals(1, consultor.clientesAtivos());

		consultor.setMeta(new BigDecimal("900"));
		assertEquals("acima", consultor.situacaoMeta());
		consultor.setMeta(new BigDecimal("1000"));
		assertEquals("na-meta", consultor.situacaoMeta());
		consultor.setMeta(new BigDecimal("1200"));
		assertEquals("atencao", consultor.situacaoMeta());
	}

	// sem meta ou sem valor de contrato não há como avaliar: não inventa zero nem situação
	@Test
	void semDadosNaoInventaIndicador() {
		Consultor consultor = new Consultor();
		Cliente cliente = new Cliente();
		consultor.getCarteira().add(cliente);
		cliente.getContratos().add(contrato(null, "ATIVO"));
		consultor.setMeta(new BigDecimal("1000"));

		assertNull(consultor.ticketMedio());
		assertEquals("sem-dados", consultor.situacaoMeta());

		consultor.setMeta(null);
		cliente.getContratos().add(contrato("500", "ATIVO"));
		assertEquals("sem-dados", consultor.situacaoMeta());
	}

	// cria um insight só com o tipo
	private static Insight insight(String tipo) {
		Insight insight = Insight.criar(tipo);
		return insight;
	}

	// cria um contrato iniciado ontem, sem data de fim
	private static Contrato contrato(String valor, String status) {
		Contrato contrato = new Contrato();
		contrato.setDataInicio(LocalDate.now().minusDays(1));
		contrato.setValor(valor == null ? null : new BigDecimal(valor));
		contrato.setStatus(status);
		return contrato;
	}

}
