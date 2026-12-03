package br.senai.datalens.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConsultorRequestDTO(
		@NotBlank(message = "nome é obrigatório")
		@Size(max = 255, message = "nome deve ter no máximo 255 caracteres")
		String nome,
		@NotBlank(message = "email é obrigatório")
		@Email(message = "email inválido")
		@Size(max = 255, message = "email deve ter no máximo 255 caracteres")
		String email,
		@NotBlank(message = "senha é obrigatória")
		@Size(min = 8, message = "senha deve ter pelo menos 8 caracteres")
		String senha,
		@Size(max = 255, message = "área deve ter no máximo 255 caracteres")
		String area,
		@DecimalMin(value = "0.0", message = "meta não pode ser negativa")
		@Digits(integer = 13, fraction = 2, message = "meta deve ter no máximo 13 dígitos inteiros e 2 decimais")
		BigDecimal meta) {
}
