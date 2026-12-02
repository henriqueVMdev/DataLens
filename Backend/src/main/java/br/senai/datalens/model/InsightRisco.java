package br.senai.datalens.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

// Insight de risco (ex.: concentração da carteira em um segmento)
@Entity
@DiscriminatorValue(InsightRisco.TIPO)
public class InsightRisco extends Insight {

	public static final String TIPO = "risco";

	@Override
	public String getTipo() {
		return TIPO;
	}

	@Override
	public String gerarResumo() {
		return "Atenção: " + getDescricao();
	}

}
