package br.senai.datalens;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DatalensApplication {

	// fuso dos horários gravados (LocalDateTime.now(), LocalDate.now()); o container do Render roda em UTC
	static final String FUSO = "America/Sao_Paulo";

	public static void main(String[] args) {
		TimeZone.setDefault(TimeZone.getTimeZone(FUSO));
		SpringApplication.run(DatalensApplication.class, args);
	}

}
