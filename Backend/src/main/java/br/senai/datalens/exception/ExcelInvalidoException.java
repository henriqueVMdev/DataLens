package br.senai.datalens.exception;

// Planilha que não dá para processar: formato não aceito, vazia, corrompida ou sem registros (HTTP 400)
public class ExcelInvalidoException extends RuntimeException {

	public ExcelInvalidoException(String mensagem) {
		super(mensagem);
	}

}
