package br.senai.datalens.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

// Cadastro manual de clientes (CRUD). A padronização e o nível vêm do Python, com as mesmas regras do upload.
@Service
@Transactional
public class ClienteService {

	private final ClienteRepository clientes;
	private final ConsultorRepository consultores;
	private final ProcessamentoClient processamento;

	public ClienteService(ClienteRepository clientes, ConsultorRepository consultores,
			ProcessamentoClient processamento) {
		this.clientes = clientes;
		this.consultores = consultores;
		this.processamento = processamento;
	}

	// um cliente pelo id (404 se não existir)
	@Transactional(readOnly = true)
	public ClienteDTO buscar(Integer id) {
		return ClienteDTO.de(encontrar(id));
	}

	// cria um cliente; código já cadastrado = ClienteDuplicadoException (409)
	public ClienteDTO criar(ClienteRequestDTO dados) {
		String codigo = dados.codigo().trim();
		if (clientes.findByCodigoInterno(codigo).isPresent()) {
			throw new ClienteDuplicadoException(codigo);
		}
		return ClienteDTO.de(salvar(new Cliente(), dados, codigo));
	}

	// substitui os dados do cliente; o código só pode mudar para um que ninguém mais usa
	public ClienteDTO atualizar(Integer id, ClienteRequestDTO dados) {
		Cliente cliente = encontrar(id);
		String codigo = dados.codigo().trim();
		clientes.findByCodigoInterno(codigo)
				.filter(outro -> !outro.getIdCliente().equals(id))
				.ifPresent(outro -> {
					throw new ClienteDuplicadoException(codigo);
				});
		return ClienteDTO.de(salvar(cliente, dados, codigo));
	}

	// apaga o cliente junto com os contratos e insights dele (cascata nas entidades)
	public void excluir(Integer id) {
		clientes.delete(encontrar(id));
	}

	// padroniza no Python, confere o consultor e grava
	private Cliente salvar(Cliente cliente, ClienteRequestDTO dados, String codigo) {
		ClientePadronizadoDTO padronizado = processamento.padronizarCliente(dados);
		if (!padronizado.valido()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem(padronizado.problemas()));
		}
		Consultor consultor = consultores.findById(dados.idConsultor())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Consultor não encontrado."));
		cliente.setCodigoInterno(codigo);
		cliente.setNome(padronizado.nome());
		cliente.setSegmento(padronizado.segmento());
		cliente.setFaturamento(padronizado.faturamento());
		cliente.setNivel(padronizado.nivel());
		cliente.setConsultor(consultor);
		return clientes.save(cliente);
	}

	private Cliente encontrar(Integer id) {
		return clientes.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado."));
	}

	// "segmento: Segmento não reconhecido. Sugestão: Indústria." para cada problema, numa mensagem só
	private static String mensagem(List<ProblemaDTO> problemas) {
		return problemas.stream()
				.map(problema -> problema.campo() + ": " + problema.mensagem()
						+ (problema.valorSugerido() == null ? "" : " Sugestão: " + problema.valorSugerido() + "."))
				.collect(Collectors.joining(" "));
	}

}
