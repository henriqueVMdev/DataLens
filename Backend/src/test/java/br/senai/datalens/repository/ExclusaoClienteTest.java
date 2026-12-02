package br.senai.datalens.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import br.senai.datalens.model.Cliente;
import br.senai.datalens.model.Consultor;
import br.senai.datalens.model.Contrato;
import br.senai.datalens.model.Insight;
import br.senai.datalens.model.Servico;
import br.senai.datalens.service.ClienteService;
import br.senai.datalens.service.ProcessamentoClient;
import jakarta.persistence.EntityManager;

// DELETE de cliente no banco: some o cliente, os contratos e os insights dele; o resto da carteira fica
@DataJpaTest
@Import(ClienteService.class)
@AutoConfigureTestDatabase(replace = Replace.NONE)
class ExclusaoClienteTest {

	@MockitoBean
	private ProcessamentoClient processamento; // a exclusão não chama o Python

	@Autowired
	private ClienteService clientesService;
	@Autowired
	private ClienteRepository clientes;
	@Autowired
	private ContratoRepository contratos;
	@Autowired
	private InsightRepository insights;
	@Autowired
	private EntityManager banco;

	@Test
	void excluirApagaContratosEInsightsDoCliente() {
		Consultor ana = salvar(consultor());
		Servico cloud = salvar(servico());
		Cliente alvo = salvar(cliente(ana, "1001"));
		Cliente outro = salvar(cliente(ana, "1002"));
		Contrato contratoDoAlvo = salvar(contrato(alvo, cloud));
		salvar(contrato(outro, cloud));
		salvar(insight(alvo, null)); // ligado ao cliente
		salvar(insight(null, contratoDoAlvo)); // ligado só ao contrato do cliente
		salvar(insight(null, null)); // da carteira toda: fica
		banco.flush();
		banco.clear();

		clientesService.excluir(alvo.getIdCliente());
		banco.flush();

		assertThat(clientes.findAll()).extracting(Cliente::getCodigoInterno).containsExactly("1002");
		assertThat(contratos.count()).isEqualTo(1);
		assertThat(insights.count()).isEqualTo(1);
	}

	private <T> T salvar(T entidade) {
		banco.persist(entidade);
		return entidade;
	}

	private static Consultor consultor() {
		Consultor consultor = new Consultor();
		consultor.setNome("Ana");
		consultor.setEmail("ana@exemplo.com");
		consultor.setSenha("senha-teste");
		return consultor;
	}

	private static Servico servico() {
		Servico servico = new Servico();
		servico.setNome("Cloud");
		return servico;
	}

	private static Cliente cliente(Consultor consultor, String codigo) {
		Cliente cliente = new Cliente();
		cliente.setCodigoInterno(codigo);
		cliente.setNome("Cliente " + codigo);
		cliente.setSegmento("Indústria");
		cliente.setNivel('A');
		cliente.setFaturamento(new BigDecimal("200000"));
		cliente.setConsultor(consultor);
		return cliente;
	}

	private static Contrato contrato(Cliente cliente, Servico servico) {
		Contrato contrato = new Contrato();
		contrato.setCliente(cliente);
		contrato.setServico(servico);
		return contrato;
	}

	private static Insight insight(Cliente cliente, Contrato contrato) {
		Insight insight = new Insight();
		insight.setTipo("risco");
		insight.setDescricao("insight de teste");
		insight.setCliente(cliente);
		insight.setContrato(contrato);
		return insight;
	}

}
