package br.senai.datalens.exception;

import java.util.List;

// Planilha sem uma ou mais colunas obrigatórias: nada é gravado (HTTP 400)
public class ColunaObrigatoriaException extends RuntimeException {

	private final List<String> colunas;

	public ColunaObrigatoriaException(List<String> colunas) {
		super("Coluna(s) obrigatória(s) ausente(s) na planilha: " + String.join(", ", colunas) + ".");
		this.colunas = List.copyOf(colunas);
	}

	public List<String> getColunas() {
		return colunas;
	}

}
