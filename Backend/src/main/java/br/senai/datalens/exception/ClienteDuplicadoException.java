package br.senai.datalens.exception;

// Já existe cliente com o mesmo código CTI (HTTP 409)
public class ClienteDuplicadoException extends RuntimeException {

	public ClienteDuplicadoException(String codigo) {
		super("Já existe um cliente com o código " + codigo + ".");
	}

}
