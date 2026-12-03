# Automação Industrial: relação com o DataLens

## Escopo

O DataLens é um sistema de gestão da carteira comercial. **Sensores, atuadores e CLP não se aplicam a este projeto**:
os dados vêm de planilhas preenchidas por pessoas, e não de equipamentos de chão de fábrica. Ainda assim, o sistema
segue o mesmo ciclo de um sistema de automação (coletar, tratar, armazenar e monitorar), e as comparações abaixo
mostram onde os conceitos da disciplina aparecem.

## A planilha como coleta de dados

Na indústria, a coleta é feita por sensores ligados a um CLP, que lê sinais em ciclos e os disponibiliza para um
sistema supervisório. No DataLens, a "coleta" é o envio da planilha Excel pelo consultor:

| Automação industrial | DataLens |
|---|---|
| Sensor mede uma grandeza física | Consultor registra a carteira na planilha |
| CLP lê o sinal e filtra ruído | Serviço Python lê a planilha e padroniza grafias ("IND.", "Industria" → "Indústria") |
| Valor fora da faixa gera alarme | Campo vazio ou inválido gera problema por linha; nada é gravado |
| Historiador grava as leituras | PostgreSQL grava clientes, contratos e insights |
| Registro de eventos do processo | Telemetria registra cada envio (quem, quando, arquivo, resultado) |

A diferença principal é a frequência: um CLP lê sinais em milissegundos, de forma contínua; o DataLens recebe um lote
de dados quando alguém envia a planilha.

## Protocolo usado (HTTP/REST) e protocolos industriais (teórico)

As partes do DataLens conversam por **HTTP/REST com JSON**: o navegador chama a API Java, e a API chama o serviço
Python. Na indústria, os protocolos mais comuns entre equipamentos são o Modbus e o OPC-UA.

| Característica | HTTP/REST (usado no DataLens) | Modbus (teórico) | OPC-UA (teórico) |
|---|---|---|---|
| Uso típico | Sistemas web e integração entre serviços | Leitura e escrita de registradores em CLPs e inversores | Integração entre CLPs, supervisórios e sistemas de gestão |
| Modelo | Requisição e resposta, cliente-servidor | Mestre-escravo (RTU) ou cliente-servidor (TCP) | Cliente-servidor e publicação/assinatura |
| Formato dos dados | Texto (JSON), legível | Registradores numéricos de 16 bits, sem significado próprio | Modelo de informação com tipos, nomes e hierarquia |
| Segurança | HTTPS (TLS) e token JWT | Nenhuma nativa | Criptografia, assinatura e autenticação nativas |
| Tempo real | Não garantido | Adequado para ciclos curtos | Adequado, com mais sobrecarga que o Modbus |

Se o DataLens um dia recebesse dados direto de máquinas (por exemplo, consumo de link de cada cliente medido por um
equipamento), o caminho natural seria um gateway lendo OPC-UA ou Modbus e enviando os dados à API por HTTP, como já
acontece com a planilha.

## O dashboard como monitoramento

O dashboard cumpre o papel de um supervisório (SCADA/IHM): mostra o estado atual em indicadores (total de clientes,
nível A, faturamento médio), gráficos de distribuição e evolução, e destaca situações que pedem ação, como os insights
de risco e de oportunidade. A tela de Qualidade dos Dados funciona como o painel de alarmes, mostrando o resultado de
cada envio e as limitações da base.

Prints das telas em [`docs/prints/`](prints/): `desktop-dashboard.png` (visão geral), `desktop-qualidade.png`
(resultado dos envios) e `desktop-importacao.png` (coleta e validação).
