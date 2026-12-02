package br.senai.datalens.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import br.senai.datalens.dto.ClienteDTO;
import br.senai.datalens.dto.ClientePadronizadoDTO;
import br.senai.datalens.dto.ClienteRequestDTO;
import br.senai.datalens.dto.ProblemaDTO;
import br.senai.datalens.exception.ClienteDuplicadoException;
import br.senai.datalens.model.Cliente;
import br.senai.datalens.model.Consultor;
import br.senai.datalens.repository.ClienteRepository;
import br.senai.datalens.repository.ConsultorRepository;

// CRUD de clientes com banco e Python simulados: grava o que o Python padronizou e barra código repetido
class ClienteServiceTest {

	private static final ClienteRequestDTO PEDIDO = new ClienteRequestDTO(" 1001 ", "Metalúrgica", "IND.", "R$500k–R$2M", 1);
	private static final ClientePadronizadoDTO PADRONIZADO = new ClientePadronizadoDTO(true, "Metalúrgica", "Indústria",
			new BigDecimal("1250000.00"), 'A', List.of());

	private final ClienteRepository clientes = mock(ClienteRepository.class);
	private final ConsultorRepository consultores = mock(ConsultorRepository.class);
	private final ProcessamentoClient processamento = mock(ProcessamentoClient.class);
	private final ClienteService servico = new ClienteService(clientes, consultores, processamento);

	private final Consultor ana = new Consultor();

	@BeforeEach
	void preparar() {
		ana.setNome("Ana");
		when(consultores.findById(1)).thenReturn(Optional.of(ana));
		when(processamento.padronizarCliente(PEDIDO)).thenReturn(PADRONIZADO);
		when(clientes.save(any())).thenAnswer(chamada -> chamada.getArgument(0));
	}

	@Test
	void criaComOsValoresPadronizadosPeloPython() {
		when(clientes.findByCodigoInterno("1001")).thenReturn(Optional.empty());

		ClienteDTO criado = servico.criar(PEDIDO);

		Cliente salvo = clienteSalvo();
		assertThat(salvo.getCodigoInterno()).isEqualTo("1001"); // espaços do código removidos
		assertThat(salvo.getSegmento()).isEqualTo("Indústria");
		assertThat(salvo.getFaturamento()).isEqualByComparingTo("1250000");
		assertThat(salvo.getNivel()).isEqualTo('A');
		assertThat(salvo.getConsultor()).isSameAs(ana);
		assertThat(criado.consultor()).isEqualTo("Ana");
	}

	@Test
	void codigoJaCadastradoNaoCria() {
		when(clientes.findByCodigoInterno("1001")).thenReturn(Optional.of(new Cliente()));

		assertThatThrownBy(() -> servico.criar(PEDIDO))
				.isInstanceOf(ClienteDuplicadoException.class)
				.hasMessage("Já existe um cliente com o código 1001.");
		verify(clientes, never()).save(any());
	}

	@Test
	void dadoInvalidoNoPythonVira400ComOsProblemas() {
		when(clientes.findByCodigoInterno("1001")).thenReturn(Optional.empty());
		when(processamento.padronizarCliente(PEDIDO)).thenReturn(new ClientePadronizadoDTO(false, null, null, null, null,
				List.of(new ProblemaDTO(null, "segmento", "Segmento não reconhecido.", "IND.", "Indústria"))));

		assertThatThrownBy(() -> servico.criar(PEDIDO))
				.isInstanceOfSatisfying(ResponseStatusException.class, erro -> {
					assertThat(erro.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
					assertThat(erro.getReason()).isEqualTo("segmento: Segmento não reconhecido. Sugestão: Indústria.");
				});
		verify(clientes, never()).save(any());
	}

	@Test
	void consultorInexistenteVira400() {
		when(clientes.findByCodigoInterno("1001")).thenReturn(Optional.empty());
		when(consultores.findById(1)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> servico.criar(PEDIDO)).hasMessageContaining("Consultor não encontrado.");
		verify(clientes, never()).save(any());
	}

	@Test
	void atualizarMantendoOProprioCodigoFunciona() {
		Cliente existente = clienteComId(7);
		when(clientes.findById(7)).thenReturn(Optional.of(existente));
		when(clientes.findByCodigoInterno("1001")).thenReturn(Optional.of(existente));

		servico.atualizar(7, PEDIDO);

		assertThat(clienteSalvo()).isSameAs(existente);
		assertThat(existente.getSegmento()).isEqualTo("Indústria");
	}

	@Test
	void atualizarParaCodigoDeOutroClienteNaoGrava() {
		when(clientes.findById(7)).thenReturn(Optional.of(clienteComId(7)));
		when(clientes.findByCodigoInterno("1001")).thenReturn(Optional.of(clienteComId(8)));

		assertThatThrownBy(() -> servico.atualizar(7, PEDIDO)).isInstanceOf(ClienteDuplicadoException.class);
		verify(clientes, never()).save(any());
	}

	@Test
	void clienteInexistenteVira404() {
		when(clientes.findById(99)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> servico.buscar(99))
				.isInstanceOfSatisfying(ResponseStatusException.class,
						erro -> assertThat(erro.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
		assertThatThrownBy(() -> servico.excluir(99)).isInstanceOf(ResponseStatusException.class);
		verify(clientes, never()).delete(any());
	}

	private Cliente clienteSalvo() {
		ArgumentCaptor<Cliente> captor = ArgumentCaptor.forClass(Cliente.class);
		verify(clientes).save(captor.capture());
		return captor.getValue();
	}

	// cliente "já gravado": o id é gerado pelo banco, então é preenchido por reflexão só no teste
	private static Cliente clienteComId(int id) {
		Cliente cliente = new Cliente();
		org.springframework.test.util.ReflectionTestUtils.setField(cliente, "idCliente", id);
		cliente.setConsultor(new Consultor());
		return cliente;
	}

}
