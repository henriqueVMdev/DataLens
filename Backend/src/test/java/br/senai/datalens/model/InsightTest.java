package br.senai.datalens.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

// Herança e polimorfismo do Insight: o tipo escolhe a subclasse e cada uma gera o próprio resumo
class InsightTest {

	@Test
	void tipoEscolheASubclasse() {
		assertThat(Insight.criar("risco")).isInstanceOf(InsightRisco.class);
		assertThat(Insight.criar("OPORTUNIDADE")).isInstanceOf(InsightOportunidade.class);
	}

	@Test
	void cadaSubclasseGeraOProprioResumo() {
		Insight risco = Insight.criar("risco");
		risco.setDescricao("75% dos clientes estão no segmento Indústria.");
		Insight oportunidade = Insight.criar("oportunidade");
		oportunidade.setDescricao("Metalúrgica (nível A) contrata apenas Cloud.");

		// mesma chamada, comportamento de cada subclasse
		assertThat(List.of(risco, oportunidade)).extracting(Insight::gerarResumo).containsExactly(
				"Atenção: 75% dos clientes estão no segmento Indústria.",
				"Oportunidade: Metalúrgica (nível A) contrata apenas Cloud.");
		assertThat(risco.getTipo()).isEqualTo("risco");
	}

	@Test
	void tipoDesconhecidoNaoViraInsight() {
		assertThatThrownBy(() -> Insight.criar("performance"))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage("Tipo de insight desconhecido: performance");
	}

}
