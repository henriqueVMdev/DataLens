package br.senai.datalens.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// Corpo do POST/PUT /clientes. Segmento e faturamento (valor ou faixa, como na planilha) são padronizados
// pelo Python, que também calcula o nível; por isso o nível não vem aqui.
public record ClienteRequestDTO(
		@NotBlank(message = "é obrigatório") String codigo,
		@NotBlank(message = "é obrigatório") String nome,
		@NotBlank(message = "é obrigatório") String segmento,
		@NotBlank(message = "é obrigatório") String faturamento,
		@NotNull(message = "é obrigatório") Integer idConsultor) {
}
