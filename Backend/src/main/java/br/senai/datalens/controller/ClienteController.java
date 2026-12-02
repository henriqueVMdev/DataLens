package br.senai.datalens.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import br.senai.datalens.dto.ClienteDTO;
import br.senai.datalens.dto.ClienteRequestDTO;
import br.senai.datalens.service.CarteiraService;
import br.senai.datalens.service.ClienteService;
import jakarta.validation.Valid;

// CRUD de clientes: /api/clientes
@RestController
@RequestMapping("/clientes")
public class ClienteController {

	private final CarteiraService carteira;
	private final ClienteService clientes;

	public ClienteController(CarteiraService carteira, ClienteService clientes) {
		this.carteira = carteira;
		this.clientes = clientes;
	}

	// GET /clientes?consultor=ID (filtro opcional) -> 200
	@GetMapping
	public List<ClienteDTO> listar(@RequestParam(name = "consultor", required = false) Integer idConsultor) {
		return carteira.listarClientes(idConsultor);
	}

	// GET /clientes/{id} -> 200 ou 404
	@GetMapping("/{id}")
	public ClienteDTO buscar(@PathVariable Integer id) {
		return clientes.buscar(id);
	}

	// POST /clientes -> 201 com o endereço do cliente criado (400 dados inválidos, 409 código repetido)
	@PostMapping
	public ResponseEntity<ClienteDTO> criar(@Valid @RequestBody ClienteRequestDTO dados) {
		ClienteDTO criado = clientes.criar(dados);
		URI endereco = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
				.buildAndExpand(criado.idCliente()).toUri();
		return ResponseEntity.created(endereco).body(criado);
	}

	// PUT /clientes/{id} -> 200 (404 inexistente, 400 dados inválidos, 409 código repetido)
	@PutMapping("/{id}")
	public ClienteDTO atualizar(@PathVariable Integer id, @Valid @RequestBody ClienteRequestDTO dados) {
		return clientes.atualizar(id, dados);
	}

	// DELETE /clientes/{id} -> 204 (404 inexistente)
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> excluir(@PathVariable Integer id) {
		clientes.excluir(id);
		return ResponseEntity.noContent().build();
	}

}
