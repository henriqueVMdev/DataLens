package br.senai.datalens.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import br.senai.datalens.model.Cliente;
import br.senai.datalens.model.Insight;

// Acesso aos insights no banco
public interface InsightRepository extends JpaRepository<Insight, Integer> {

	// left join: mantém os insights sem cliente (carteira toda) junto com os dos clientes do consultor;
	// mais recentes primeiro (idConsultor nulo = todos)
	@Query("""
			select i from Insight i
			left join i.cliente c
			where :idConsultor is null or c is null or c.consultor.idConsultor = :idConsultor
			order by i.dataGeracao desc
			""")
	List<Insight> listar(Integer idConsultor);

	// apaga os insights dos clientes informados e os da carteira toda (sem cliente); os demais ficam
	@Modifying(flushAutomatically = true)
	@Query("delete from Insight i where i.cliente in :clientes or i.cliente is null")
	void apagarDosClientesEDaCarteira(Collection<Cliente> clientes);

}
