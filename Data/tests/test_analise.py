"""Cálculos estatísticos com carteira fictícia e resultado esperado calculado à mão."""

import math

from fastapi.testclient import TestClient

from app.analise import analisar
from app.main import app


def cliente(nome, segmento, nivel, faturamento, *contratos):
    """Cliente no formato que o Java envia; contratos = pares (serviço, data ou None)."""
    return {"nome": nome, "segmento": segmento, "nivel": nivel, "faturamento": faturamento,
            "contratos": [{"servico": servico, "dataInicio": data} for servico, data in contratos]}


# faturamento ordenado: 30.000, 50.000, 100.000, 200.000
CARTEIRA = [
    cliente("Alfa", "Indústria", "A", 200000, ("Cloud", "2026-01-10"), ("Telefonia IP", "2026-01-20")),
    cliente("Beta", "Indústria", "B", 100000, ("Cloud", "2026-02-05")),
    cliente("Gama", "Comércio", "C", 50000, ("Cloud", None)),
    cliente("Delta", "Comércio", "C", 30000),
]


def test_medidas_do_faturamento():
    medidas = analisar(CARTEIRA)["faturamento"]
    # média = 380.000 / 4; mediana = (50.000 + 100.000) / 2
    # desvio amostral = raiz((105.000² + 5.000² + 45.000² + 65.000²) / 3) = raiz(17.300.000.000 / 3)
    # quartis (interpolação linear): q1 = 30.000 + 0,75 × 20.000; q3 = 100.000 + 0,25 × 100.000
    assert medidas == {"quantidade": 4, "media": 95000.0, "mediana": 75000.0,
                       "desvioPadrao": round(math.sqrt(17_300_000_000 / 3), 2),
                       "minimo": 30000.0, "q1": 45000.0, "q3": 125000.0, "maximo": 200000.0}


def test_medidas_por_segmento_e_nivel():
    resultado = analisar(CARTEIRA)
    comercio, industria = resultado["faturamentoPorSegmento"]
    assert (comercio["grupo"], comercio["media"], comercio["mediana"]) == ("Comércio", 40000.0, 40000.0)
    assert (industria["grupo"], industria["media"], industria["minimo"], industria["maximo"]) == \
        ("Indústria", 150000.0, 100000.0, 200000.0)
    nivel_a = resultado["faturamentoPorNivel"][0]
    # um único cliente: média existe, desvio padrão amostral não (não inventa zero)
    assert (nivel_a["grupo"], nivel_a["media"], nivel_a["desvioPadrao"]) == ("A", 200000.0, None)


def test_proporcoes_e_modas():
    resultado = analisar(CARTEIRA)
    assert resultado["niveis"] == [{"nome": "C", "quantidade": 2, "percentual": 50.0},
                                   {"nome": "A", "quantidade": 1, "percentual": 25.0},
                                   {"nome": "B", "quantidade": 1, "percentual": 25.0}]
    assert resultado["modaNivel"] == ["C"]
    assert resultado["modaSegmento"] == ["Comércio", "Indústria"]  # empate: 2 e 2
    assert resultado["servicos"] == [{"nome": "Cloud", "quantidade": 3, "percentual": 75.0},
                                     {"nome": "Telefonia IP", "quantidade": 1, "percentual": 25.0}]


def test_servicos_por_nivel_e_quartil_superior():
    resultado = analisar(CARTEIRA)
    # A: 2 serviços; B: 1; C: (1 + 0) / 2
    assert [(n["grupo"], n["mediaServicos"]) for n in resultado["servicosPorNivel"]] == [("A", 2.0), ("B", 1.0), ("C", 0.5)]
    assert resultado["quartilSuperior"] == {"limite": 125000.0, "clientes": [{"nome": "Alfa", "faturamento": 200000.0}]}


def test_dados_dos_graficos():
    resultado = analisar(CARTEIRA)
    # Sturges com 4 valores: log2(4) + 1 = 3 faixas de (200.000 - 30.000) / 3 de largura
    assert [faixa["quantidade"] for faixa in resultado["histograma"]] == [2, 1, 1]
    assert resultado["histograma"][0]["inicio"] == 30000.0
    assert resultado["histograma"][-1]["fim"] == 200000.0
    assert {"nome": "Alfa", "faturamento": 200000.0, "servicos": 2} in resultado["dispersao"]
    assert resultado["contratacoesPorMes"] == [{"mes": "2026-01", "quantidade": 2}, {"mes": "2026-02", "quantidade": 1}]
    assert resultado["contratosSemData"] == 1


def test_qui_quadrado_segmento_nivel():
    teste = analisar(CARTEIRA)["testes"][1]
    # tabela Comércio (A0 B0 C2) × Indústria (A1 B1 C0); esperadas 0,5 / 0,5 / 1 em cada linha
    # qui² = 4 × (0,5²/0,5) + 2 × (1²/1) = 4; gl = 2 -> p = e^-2
    assert teste["aplicado"] is True
    assert teste["estatistica"] == 4.0
    assert teste["valorP"] == round(math.exp(-2), 4)
    assert teste["rejeitaHipoteseNula"] is False
    assert "regra de Cochran" in teste["conclusao"]  # esperadas < 1: avisa que é pouco confiável


def test_spearman_faturamento_servicos():
    teste = analisar(CARTEIRA)["testes"][2]
    # postos do faturamento 4,3,2,1; dos serviços 4; 2,5; 2,5; 1 -> rho = 4,5 / raiz(5 × 4,5)
    assert teste["coeficiente"] == round(4.5 / math.sqrt(22.5), 4)
    assert teste["rejeitaHipoteseNula"] is False  # p ≈ 0,051 com só 4 clientes
    assert teste["conclusao"].startswith("Não há evidência")


def test_shapiro_wilk_roda_e_interpreta():
    teste = analisar(CARTEIRA)["testes"][0]
    assert teste["aplicado"] is True
    assert 0 <= teste["valorP"] <= 1
    assert teste["rejeitaHipoteseNula"] == (teste["valorP"] < 0.05)


def test_base_pequena_nao_inventa_resultado():
    resultado = analisar([cliente("Alfa", "Indústria", "A", 200000), cliente("Beta", "Comércio", "C", None)])
    shapiro, qui_quadrado, spearman = resultado["testes"]
    assert shapiro["aplicado"] is False and shapiro["valorP"] is None  # só 1 faturamento
    assert spearman["aplicado"] is False and spearman["valorP"] is None
    # 2 segmentos × 2 níveis: o teste é calculável, mas avisa que não é confiável
    assert "regra de Cochran" in qui_quadrado["conclusao"]
    assert resultado["faturamento"]["quantidade"] == 1  # cliente sem faturamento fica de fora
    assert any("sem faturamento" in aviso for aviso in resultado["limitacoes"])


def test_carteira_vazia():
    resultado = analisar([])
    assert resultado["totalClientes"] == 0
    assert resultado["faturamento"]["media"] is None
    assert resultado["histograma"] == [] and resultado["contratacoesPorMes"] == []
    assert resultado["limitacoes"] == ["Nenhum cliente na carteira selecionada: não há o que analisar."]


def test_endpoint_analisar():
    resposta = TestClient(app).post("/analisar", json={"clientes": CARTEIRA})
    assert resposta.status_code == 200
    assert resposta.json()["totalClientes"] == 4
