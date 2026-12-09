package br.senai.datalens;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.ZoneId;
import java.util.TimeZone;

import org.junit.jupiter.api.Test;

// Os testes rodam no mesmo fuso que o main define para a API (argLine do surefire no pom.xml)
class FusoHorarioTest {

	@Test
	void fusoPadraoEOdeSaoPaulo() {
		assertThat(TimeZone.getDefault().getID()).isEqualTo(DatalensApplication.FUSO);
		assertThat(ZoneId.systemDefault()).isEqualTo(ZoneId.of("America/Sao_Paulo"));
	}

}
