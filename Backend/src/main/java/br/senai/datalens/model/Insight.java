package br.senai.datalens.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

// Análise gerada a partir dos dados. Classe abstrata: cada tipo é uma subclasse (InsightRisco, InsightOportunidade)
// gravada na mesma tabela; a coluna "tipo" diz qual subclasse é (herança SINGLE_TABLE, sem tabela nova).
@Entity
@Table(name = "insights")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo")
public abstract class Insight {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer idInsight;

	@Column(length = 1000)
	private String descricao;

	// rótulo exibido no card do dashboard (ex: "Risco de Churn")
	private String tag;

	private Double valor;

	private LocalDateTime dataGeracao;

	// cliente e contrato são opcionais: há insights da carteira toda (ex: "42% dos clientes nível A...")
	@ManyToOne
	@JoinColumn(name = "id_cliente")
	private Cliente cliente;

	@ManyToOne
	@JoinColumn(name = "id_contrato")
	private Contrato contrato;

	// cria a subclasse certa para o tipo informado pelo Python ("risco" ou "oportunidade")
	public static Insight criar(String tipo) {
		return switch (String.valueOf(tipo).toLowerCase()) {
			case InsightRisco.TIPO -> new InsightRisco();
			case InsightOportunidade.TIPO -> new InsightOportunidade();
			default -> throw new IllegalArgumentException("Tipo de insight desconhecido: " + tipo);
		};
	}

	// tipo do insight, definido por cada subclasse
	public abstract String getTipo();

	// resumo em uma linha para exibição; cada subclasse monta o seu (polimorfismo)
	public abstract String gerarResumo();

	// chamado automaticamente pelo JPA ao salvar
	@PrePersist
	public void gerar() {
		dataGeracao = LocalDateTime.now();
	}

	// getters e setters
	public Integer getIdInsight() {
		return idInsight;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public String getTag() {
		return tag;
	}

	public void setTag(String tag) {
		this.tag = tag;
	}

	public Double getValor() {
		return valor;
	}

	public void setValor(Double valor) {
		this.valor = valor;
	}

	public LocalDateTime getDataGeracao() {
		return dataGeracao;
	}

	public Cliente getCliente() {
		return cliente;
	}

	public void setCliente(Cliente cliente) {
		this.cliente = cliente;
	}

	public Contrato getContrato() {
		return contrato;
	}

	public void setContrato(Contrato contrato) {
		this.contrato = contrato;
	}

}
