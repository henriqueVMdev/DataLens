"""API do serviço de processamento: chamada só pelo backend Java, nunca pelo front."""

from fastapi import Body, FastAPI, UploadFile

from app.analise import analisar
from app.processamento import padronizar_cliente, processar

app = FastAPI(title="DataLens - Processamento de planilhas")


@app.post("/processar")
async def processar_planilha(arquivo: UploadFile) -> dict:
    """Recebe a planilha (campo multipart "arquivo") e devolve o resultado da validação/padronização."""
    return processar(await arquivo.read(), arquivo.filename or "")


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
