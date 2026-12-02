package br.senai.datalens.dto;

import java.math.BigDecimal;
import java.util.List;

// Contrato Java <-> Python: resposta do POST /padronizar-cliente
// valido = true  -> nome, segmento, faturamento e nível prontos para gravar
// valido = false -> problemas lista o que está errado (nada é gravado)
public record ClientePadronizadoDTO(
		boolean valido,
		String nome,
		String segmento,
		BigDecimal faturamento,
		Character nivel,
		List<ProblemaDTO> problemas) {
}
