package br.senai.datalens.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

// Insight de oportunidade comercial (ex.: cross-sell, expansão de serviços)
@Entity
@DiscriminatorValue(InsightOportunidade.TIPO)
public class InsightOportunidade extends Insight {

	public static final String TIPO = "oportunidade";

	@Override
	public String getTipo() {
		return TIPO;
	}

	@Override
	public String gerarResumo() {
		return "Oportunidade: " + getDescricao();
	}

}
