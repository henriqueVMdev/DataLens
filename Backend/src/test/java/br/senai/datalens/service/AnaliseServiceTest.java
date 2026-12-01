package br.senai.datalens.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import br.senai.datalens.dto.CarteiraAnaliseDTO;
import br.senai.datalens.dto.CarteiraAnaliseDTO.ClienteAnalise;
import br.senai.datalens.dto.CarteiraAnaliseDTO.ContratoAnalise;
import br.senai.datalens.model.Cliente;
import br.senai.datalens.model.Contrato;
import br.senai.datalens.model.Servico;
import br.senai.datalens.repository.ClienteRepository;

// A carteira lida do banco chega ao Python sem perder nem inventar dados
class AnaliseServiceTest {

	private final ClienteRepository clientes = mock(ClienteRepository.class);
	private final ProcessamentoClient processamento = mock(ProcessamentoClient.class);
	private final AnaliseService analise = new AnaliseService(clientes, processamento);

	@Test
	void enviaCarteiraDoConsultorAoPythonEDevolveOResultado() {
		Cliente alfa = cliente("Alfa", "Indústria", 'A', new BigDecimal("200000.00"));
		alfa.getContratos().add(contrato(alfa, "Cloud", LocalDate.of(2026, 1, 10)));
		alfa.getContratos().add(contrato(alfa, "Telefonia IP", null));
		Cliente beta = cliente("Beta", "Comércio", 'C', null);
		when(clientes.listarComContratos(7)).thenReturn(List.of(alfa, beta));
		Map<String, Object> calculos = Map.of("totalClientes", 2);
		when(processamento.analisar(any())).thenReturn(calculos);

		Map<String, Object> resposta = analise.analisar(7);

		ArgumentCaptor<CarteiraAnaliseDTO> enviada = ArgumentCaptor.forClass(CarteiraAnaliseDTO.class);
		verify(processamento).analisar(enviada.capture());
		assertThat(enviada.getValue().clientes()).containsExactly(
				new ClienteAnalise("Alfa", "Indústria", 'A', new BigDecimal("200000.00"), List.of(
						new ContratoAnalise("Cloud", LocalDate.of(2026, 1, 10)),
						new ContratoAnalise("Telefonia IP", null))),
				// sem faturamento e sem contratos: segue nulo/vazio, o Python reporta a limitação
				new ClienteAnalise("Beta", "Comércio", 'C', null, List.of()));
		assertThat(resposta).isSameAs(calculos);
	}

	private static Cliente cliente(String nome, String segmento, char nivel, BigDecimal faturamento) {
		Cliente cliente = new Cliente();
		cliente.setNome(nome);
		cliente.setSegmento(segmento);
		cliente.setNivel(nivel);
		cliente.setFaturamento(faturamento);
		return cliente;
	}

	private static Contrato contrato(Cliente cliente, String nomeServico, LocalDate dataInicio) {
		Servico servico = new Servico();
		servico.setNome(nomeServico);
		Contrato contrato = new Contrato();
		contrato.setCliente(cliente);
		contrato.setServico(servico);
		contrato.setDataInicio(dataInicio);
		return contrato;
	}

}
