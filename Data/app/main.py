"""API do serviço de processamento: chamada só pelo backend Java, nunca pelo front."""

import logging

from fastapi import Body, FastAPI, UploadFile
from fastapi.responses import JSONResponse

from app.analise import analisar
from app.processamento import padronizar_cliente, processar

app = FastAPI(title="DataLens - Processamento de planilhas")
log = logging.getLogger(__name__)

MENSAGEM_ERRO_INESPERADO = ("Não foi possível processar a planilha: algum valor está num formato inesperado. "
                            "Confira os dados e envie de novo.")


@app.post("/processar")
async def processar_planilha(arquivo: UploadFile) -> dict:
    """Recebe a planilha (campo multipart "arquivo") e devolve o resultado da validação/padronização.
    Erro inesperado vira 422 no mesmo formato da resposta, com um problema do arquivo, em vez de 500."""
    conteudo = await arquivo.read()
    try:
        return processar(conteudo, arquivo.filename or "")
    except Exception:
        log.exception("Erro inesperado ao processar %s", arquivo.filename)
        problema = {"linha": None, "campo": "arquivo", "mensagem": MENSAGEM_ERRO_INESPERADO,
                    "valorOriginal": None, "valorSugerido": None}
        return JSONResponse(status_code=422, content={"valido": False, "registrosLidos": 0, "registros": [],
                                                      "problemas": [problema], "insights": []})


@app.post("/padronizar-cliente")
def padronizar_cliente_avulso(dados: dict = Body(...)) -> dict:
    """Cadastro manual: recebe {"nome", "segmento", "faturamento"} e devolve os valores padronizados e o nível."""
    return padronizar_cliente(dados)


@app.post("/analisar")
def analisar_carteira(corpo: dict = Body(...)) -> dict:
    """Recebe a carteira lida do banco ({"clientes": [...]}) e devolve os cálculos estatísticos."""
    return analisar(corpo.get("clientes", []))


@app.get("/saude")
def saude() -> dict:
    """Verificação simples de que o serviço está no ar."""
    return {"status": "ok"}
