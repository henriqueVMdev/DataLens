"""Cálculos estatísticos da carteira (Ciência de Dados).

O Java lê a carteira do banco e manda para POST /analisar no formato:
    {"clientes": [{"nome": str, "segmento": str, "nivel": "A"|"B"|"C", "faturamento": número ou null,
                   "contratos": [{"servico": str, "dataInicio": "aaaa-mm-dd" ou null}]}]}

Devolve medidas de tendência central e dispersão do faturamento, proporções, testes de hipótese
interpretados e os dados prontos para os 4 gráficos (linha, dispersão, histograma e boxplot).
Nada é preenchido com valor inventado: o que não dá para calcular vira None e entra em "limitacoes".
"""

import math

import numpy as np
import pandas as pd
from scipy import stats

ALFA = 0.05  # nível de significância dos testes


def analisar(clientes: list[dict]) -> dict:
    """Ponto de entrada: monta as tabelas e junta todos os cálculos em uma resposta."""
    tabela = _tabela_clientes(clientes)
    datas = pd.Series([c.get("dataInicio") for cliente in clientes for c in cliente.get("contratos", [])], dtype=object)
    faturamento = tabela["faturamento"].dropna()
    return {
        "totalClientes": len(tabela),
        "faturamento": _medidas(faturamento),
        "faturamentoPorSegmento": _medidas_por_grupo(tabela, "segmento"),
        "faturamentoPorNivel": _medidas_por_grupo(tabela, "nivel"),
        "niveis": _proporcoes(tabela["nivel"]),
        "modaNivel": _moda(tabela["nivel"]),
        "segmentos": _proporcoes(tabela["segmento"]),
        "modaSegmento": _moda(tabela["segmento"]),
        "servicos": _proporcoes(pd.Series([c["servico"] for cl in clientes for c in cl.get("contratos", [])], dtype=object)),
        "servicosPorNivel": _servicos_por_nivel(tabela),
        "quartilSuperior": _quartil_superior(tabela),
        "histograma": _histograma(faturamento),
        "dispersao": _dispersao(tabela),
        "contratacoesPorMes": _contratacoes_por_mes(datas),
        "contratosSemData": int(datas.isna().sum()),
        "testes": [_shapiro_wilk(faturamento), _qui_quadrado(tabela), _spearman(tabela)],
        "limitacoes": _limitacoes(tabela, datas),
    }


def _tabela_clientes(clientes: list[dict]) -> pd.DataFrame:
    """Uma linha por cliente; "servicos" = quantidade de contratos do cliente."""
    return pd.DataFrame({
        "nome": [c.get("nome") for c in clientes],
        "segmento": [c.get("segmento") for c in clientes],
        "nivel": [c.get("nivel") for c in clientes],
        "faturamento": pd.to_numeric(pd.Series([c.get("faturamento") for c in clientes], dtype=object)),
        "servicos": [len(c.get("contratos", [])) for c in clientes],
    })


def _medidas(valores: pd.Series) -> dict:
    """Tendência central e dispersão: média, mediana, desvio padrão amostral, mínimo, quartis e máximo."""
    return {
        "quantidade": int(valores.count()),
        "media": _numero(valores.mean()),
        "mediana": _numero(valores.median()),
        "desvioPadrao": _numero(valores.std()),  # amostral (n-1); com 1 valor fica None
        "minimo": _numero(valores.min()),
        "q1": _numero(valores.quantile(0.25)),
        "q3": _numero(valores.quantile(0.75)),
        "maximo": _numero(valores.max()),
    }


def _medidas_por_grupo(tabela: pd.DataFrame, coluna: str) -> list[dict]:
    """Medidas do faturamento dentro de cada grupo (segmento ou nível); também alimenta o boxplot."""
    com_valor = tabela.dropna(subset=[coluna, "faturamento"])
    return [{"grupo": grupo, **_medidas(grupo_tabela["faturamento"])}
            for grupo, grupo_tabela in com_valor.groupby(coluna, sort=True)]


def _proporcoes(valores: pd.Series) -> list[dict]:
    """Contagem e % de cada categoria, da mais frequente para a menos frequente."""
    contagem = valores.dropna().value_counts()
    total = int(contagem.sum())
    return [{"nome": nome, "quantidade": int(qtd), "percentual": _numero(qtd * 100 / total)}
            for nome, qtd in contagem.items()]


def _moda(valores: pd.Series) -> list:
    """Moda (pode haver empate, por isso lista)."""
    return sorted(valores.dropna().mode().tolist())


def _servicos_por_nivel(tabela: pd.DataFrame) -> list[dict]:
    """Associação nível × quantidade de serviços: média de serviços por cliente em cada nível."""
    grupos = tabela.dropna(subset=["nivel"]).groupby("nivel", sort=True)["servicos"]
    return [{"grupo": nivel, "clientes": int(serie.count()), "mediaServicos": _numero(serie.mean())}
            for nivel, serie in grupos]


def _quartil_superior(tabela: pd.DataFrame) -> dict:
    """Clientes com faturamento a partir do 3º quartil (os 25% de maior faturamento)."""
    com_valor = tabela.dropna(subset=["faturamento"])
    if com_valor.empty:
        return {"limite": None, "clientes": []}
    limite = com_valor["faturamento"].quantile(0.75)
    maiores = com_valor[com_valor["faturamento"] >= limite].sort_values("faturamento", ascending=False)
    return {"limite": _numero(limite),
            "clientes": [{"nome": linha.nome, "faturamento": _numero(linha.faturamento)} for linha in maiores.itertuples()]}


def _histograma(valores: pd.Series) -> list[dict]:
    """Distribuição do faturamento em faixas; o número de faixas segue a regra de Sturges."""
    if valores.empty:
        return []
    quantidades, limites = np.histogram(valores.to_numpy(dtype=float), bins="sturges")
    return [{"inicio": _numero(limites[i]), "fim": _numero(limites[i + 1]), "quantidade": int(qtd)}
            for i, qtd in enumerate(quantidades)]


def _dispersao(tabela: pd.DataFrame) -> list[dict]:
    """Pontos faturamento × nº de serviços contratados (um por cliente com faturamento)."""
    com_valor = tabela.dropna(subset=["faturamento"])
    return [{"nome": linha.nome, "faturamento": _numero(linha.faturamento), "servicos": int(linha.servicos)}
            for linha in com_valor.itertuples()]


def _contratacoes_por_mes(datas: pd.Series) -> list[dict]:
    """Série temporal: quantidade de contratos por mês de início (contratos sem data ficam de fora)."""
    meses = pd.to_datetime(datas.dropna()).dt.strftime("%Y-%m")
    return [{"mes": mes, "quantidade": int(qtd)} for mes, qtd in meses.value_counts().sort_index().items()]


def _shapiro_wilk(faturamento: pd.Series) -> dict:
    """Shapiro-Wilk: o faturamento segue distribuição normal?"""
    teste = _teste("Shapiro-Wilk", "Faturamento", "O faturamento segue distribuição normal.")
    if faturamento.count() < 3:
        return _nao_aplicado(teste, "São necessários pelo menos 3 clientes com faturamento.")
    if faturamento.nunique() == 1:
        return _nao_aplicado(teste, "Todos os clientes têm o mesmo faturamento.")
    estatistica, p = stats.shapiro(faturamento.to_numpy(dtype=float))
    conclusao = ("O faturamento não segue distribuição normal: a mediana representa melhor o cliente típico do que a média."
                 if p < ALFA else
                 "Não há evidência de que o faturamento fuja da distribuição normal.")
    return _aplicado(teste, estatistica, p, conclusao)


def _qui_quadrado(tabela: pd.DataFrame) -> dict:
    """Qui-quadrado de independência: segmento e nível estão associados?"""
    teste = _teste("Qui-quadrado", "Segmento × Nível", "Segmento e nível do cliente são independentes.")
    cruzada = pd.crosstab(tabela["segmento"], tabela["nivel"])
    if cruzada.shape[0] < 2 or cruzada.shape[1] < 2:
        return _nao_aplicado(teste, "São necessários pelo menos 2 segmentos e 2 níveis diferentes na carteira.")
    estatistica, p, _, esperadas = stats.chi2_contingency(cruzada)
    # o nível vem do faturamento, então associação aqui = segmentos com perfis de faturamento diferentes
    conclusao = ("Há associação entre segmento e nível: alguns segmentos concentram clientes de maior (ou menor) faturamento."
                 if p < ALFA else
                 "Não há evidência de associação entre segmento e nível.")
    # regra de Cochran: o teste só é confiável se nenhuma frequência esperada < 1 e no máximo 20% forem < 5
    if (esperadas < 1).any() or (esperadas < 5).mean() > 0.2:
        conclusao += " Atenção: frequências esperadas baixas (regra de Cochran), resultado pouco confiável com esta base."
    return _aplicado(teste, estatistica, p, conclusao)


def _spearman(tabela: pd.DataFrame) -> dict:
    """Correlação de Spearman entre faturamento e nº de serviços (dados assimétricos e contagem discreta)."""
    teste = _teste("Correlação de Spearman", "Faturamento × Nº de serviços",
                   "Não há correlação entre faturamento e quantidade de serviços.")
    com_valor = tabela.dropna(subset=["faturamento"])
    if len(com_valor) < 3:
        return _nao_aplicado(teste, "São necessários pelo menos 3 clientes com faturamento.")
    if com_valor["faturamento"].nunique() == 1 or com_valor["servicos"].nunique() == 1:
        return _nao_aplicado(teste, "Faturamento ou quantidade de serviços não varia entre os clientes.")
    rho, p = stats.spearmanr(com_valor["faturamento"], com_valor["servicos"])
    if p >= ALFA:
        conclusao = "Não há evidência de correlação entre faturamento e quantidade de serviços."
    elif rho > 0:
        conclusao = "Clientes de maior faturamento tendem a contratar mais serviços."
    else:
        conclusao = "Clientes de maior faturamento tendem a contratar menos serviços."
    return {**_aplicado(teste, rho, p, conclusao), "coeficiente": _numero(rho, 4)}


def _teste(nome: str, variaveis: str, hipotese_nula: str) -> dict:
    """Campos comuns de todo teste."""
    return {"nome": nome, "variaveis": variaveis, "hipoteseNula": hipotese_nula, "alfa": ALFA}


def _aplicado(teste: dict, estatistica, p, conclusao: str) -> dict:
    """Resultado de teste executado."""
    return {**teste, "aplicado": True, "estatistica": _numero(estatistica, 4), "valorP": _numero(p, 4),
            "rejeitaHipoteseNula": bool(p < ALFA), "conclusao": conclusao}


def _nao_aplicado(teste: dict, motivo: str) -> dict:
    """Teste que a base não permite rodar: informa o motivo em vez de inventar resultado."""
    return {**teste, "aplicado": False, "estatistica": None, "valorP": None,
            "rejeitaHipoteseNula": None, "conclusao": motivo}


def _limitacoes(tabela: pd.DataFrame, datas: pd.Series) -> list[str]:
    """Avisos sobre o alcance das análises com os dados disponíveis."""
    if tabela.empty:
        return ["Nenhum cliente na carteira selecionada: não há o que analisar."]
    avisos = ["Quando a planilha informa uma faixa de faturamento, o valor usado nos cálculos é o ponto médio da faixa."]
    sem_faturamento = int(tabela["faturamento"].isna().sum())
    if sem_faturamento:
        avisos.append(f"{sem_faturamento} cliente(s) sem faturamento ficaram fora das medidas de faturamento.")
    sem_data = int(datas.isna().sum())
    if sem_data:
        avisos.append(f"{sem_data} contrato(s) sem data de contratação ficaram fora da evolução das contratações.")
    return avisos


def _numero(valor, casas: int = 2) -> float | None:
    """Número arredondado; NaN (sem dado suficiente) vira None, que é null no JSON."""
    if valor is None or (isinstance(valor, float) and math.isnan(valor)) or pd.isna(valor):
        return None
    return round(float(valor), casas)
