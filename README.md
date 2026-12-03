# DataLens

Plataforma de inteligência comercial para limpeza, análise e visualização de dados B2B. O DataLens centraliza a carteira de clientes de uma empresa, padroniza planilhas importadas e gera indicadores e insights estratégicos para times de vendas e consultoria.

## Sumário

- [Sobre o projeto](#sobre-o-projeto)
- [Tecnologias](#tecnologias)
- [Como executar](#como-executar)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Telas e rotas](#telas-e-rotas)
- [Documentação](#documentação)
- [Equipe](#equipe)

## Sobre o projeto

O DataLens é dividido em duas áreas:

- **Área pública** — página inicial de apresentação do produto e tela de login.
- **Área interna** — dashboard, importação de planilhas, análises e demais módulos de gestão da carteira de clientes, acessados após o login.

O repositório reúne as três partes do sistema: o front-end (Vue), a API (Java/Spring Boot) e o serviço de tratamento
e análise de dados (Python). O fluxo principal é: enviar a planilha → validar e padronizar no Python → gravar no
PostgreSQL → exibir o dashboard e as análises. Todos os dados do repositório são fictícios.

## Tecnologias

- [Vue 3](https://vuejs.org/) (Composition API / `<script setup>`)
- [Vite](https://vite.dev/)
- [Vue Router](https://router.vuejs.org/)
- [Tailwind CSS 4](https://tailwindcss.com/)
- [Chart.js](https://www.chartjs.org/) via [vue-chartjs](https://vue-chartjs.org/)
- [Lucide Icons](https://lucide.dev/) (`lucide-vue-next`)
- [axios](https://axios-http.com/) (chamadas à API)
- Java 21 + [Spring Boot](https://spring.io/projects/spring-boot) (Spring Security com JWT, Spring Data JPA, Flyway)
- [PostgreSQL](https://www.postgresql.org/)
- Python + [FastAPI](https://fastapi.tiangolo.com/), [pandas](https://pandas.pydata.org/) e [SciPy](https://scipy.org/)
- Docker / Docker Compose

## Como executar

Pré-requisitos: [Node.js](https://nodejs.org/) `^22.18.0` ou `>=24.12.0`.

```sh
cd Frontend

# Instalar as dependências
npm install

# Ambiente de desenvolvimento (com hot-reload)
npm run dev

# Build de produção
npm run build

# Pré-visualizar o build de produção
npm run preview
```

### Backend e processamento

Pré-requisitos: Java 21, Python 3.12+ e Docker.

```sh
# 1. Configuração (preencha DB_PASSWORD e JWT_SEGREDO)
cd Backend
cp .env.example .env

# 2a. Tudo em containers (banco + Python + API)
docker compose up -d --build

# 2b. Ou só o banco em container e o resto local
docker compose up -d postgres
cd ../Data && python3 -m venv .venv && .venv/bin/pip install -r requirements.txt
.venv/bin/uvicorn app.main:app --port 8000          # serviço Python
cd ../Backend && set -a && . ./.env && set +a && ./mvnw spring-boot:run   # API na porta 8080
```

Com o front em `npm run dev`, as chamadas a `/api` vão para a API (proxy do Vite).
Login de teste (consultores fictícios): `ana.souza@exemplo.com` / `datalens123`.

No Windows, o arquivo `.env` não é carregado automaticamente ao executar o Maven. Para iniciar a API local com as
variáveis do arquivo, use `Backend/run-local.ps1` no PowerShell. Para rodar o processamento fora do Docker, abra outro
PowerShell e execute:

```powershell
cd Data
py -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
.\.venv\Scripts\python.exe -m uvicorn app.main:app --port 8000
```

#### Usar o PostgreSQL do Azure

O backend já cria/atualiza as tabelas com Flyway ao iniciar. Para apontá-lo ao servidor Azure, copie `Backend/.env.example` para `Backend/.env` e preencha as variáveis com os dados do PostgreSQL:

```dotenv
DB_HOST=data-lens.postgres.database.azure.com
DB_PORT=5432
DB_NAME=postgres
DB_USER=datalens
DB_PASSWORD=<senha-do-usuario>
DB_SSLMODE=require
```

Confirme `DB_NAME` no portal do Azure; `postgres` é apenas o banco padrão e pode não ser o banco que você criou. Use o ponto de extremidade e o logon do administrador exibidos na página do servidor. Não compartilhe nem versione o arquivo `.env`.

No portal Azure, permita o IP público da máquina que executará a API nas regras de rede/firewall do servidor. Em seguida, inicie o serviço Python e a API localmente, carregando as variáveis do `.env` conforme o passo 2b acima. O `docker compose up -d --build` padrão usa o PostgreSQL local do Compose; para o Azure, execute a API fora desse Compose ou ajuste a configuração do serviço para apontar ao Azure.

Testes: `./mvnw test` (Backend) e `.venv/bin/pytest` (Data).

### Endpoints da API

Todas as rotas ficam sob `/api` e, exceto o login, exigem `Authorization: Bearer <token>`.

| Método | Rota | O que faz |
|---|---|---|
| POST | `/api/auth/login` | Login do consultor (devolve o token) |
| POST | `/api/importacoes` | Upload da planilha (`multipart`, campo `arquivo`) |
| GET | `/api/importacoes` | Últimos uploads (telemetria) |
| GET | `/api/dashboard?consultor=ID` | KPIs, gráficos e insights |
| GET | `/api/analises?consultor=ID` | Cálculos estatísticos (Python) |
| GET | `/api/consultores` | Consultores com indicadores |
| POST | `/api/consultores` | Cadastra consultor (JWT; 201, 409 se email já existir) |
| GET | `/api/clientes?consultor=ID` | Lista de clientes |
| GET | `/api/clientes/{id}` | Um cliente (404 se não existir) |
| POST | `/api/clientes` | Cria cliente: 201 (409 se o código já existe) |
| PUT | `/api/clientes/{id}` | Atualiza cliente: 200 |
| DELETE | `/api/clientes/{id}` | Exclui cliente com contratos e insights: 204 |

Corpo do POST/PUT de cliente: `{"codigo", "nome", "segmento", "faturamento", "idConsultor"}`. O faturamento aceita valor
ou faixa ("R$500k–R$2M"). Segmento e nível são definidos pelo Python com as mesmas regras do upload.

Corpo do `POST /api/consultores`: `{"nome", "email", "senha", "area", "meta"}`. A senha deve ter ao menos 8
caracteres e é armazenada com BCrypt. A rota exige `Authorization: Bearer <token>`.

Erros saem como `{"mensagem": "..."}` em português. Exceções próprias: `ExcelInvalidoException` (400, arquivo em formato
errado, vazio ou ilegível), `ColunaObrigatoriaException` (400, coluna faltando na planilha) e `ClienteDuplicadoException`
(409, código de cliente repetido).

Front publicado: informe o domínio dele em `CORS_ORIGENS` (no `.env`), senão o navegador bloqueia as chamadas.

### Cálculos estatísticos (Ciência de Dados)

A tela de Análises chama `GET /analises?consultor=ID` (filtro opcional). O Java lê a carteira do banco e envia ao Python
(`POST /analisar`, em `Data/app/analise.py`), que devolve:

- faturamento: média, mediana, desvio padrão amostral, mínimo, quartis e máximo (geral, por segmento e por nível);
- proporções e moda de nível, segmento e serviços; média de serviços por nível; clientes do quartil superior;
- testes de hipótese interpretados (α = 0,05): Shapiro-Wilk (normalidade do faturamento), qui-quadrado
  (segmento × nível, com aviso pela regra de Cochran) e correlação de Spearman (faturamento × nº de serviços);
- dados dos gráficos: contratações por mês (linha), dispersão, histograma (regra de Sturges) e boxplot por segmento;
- limitações da base (faixa de faturamento convertida no ponto médio, clientes sem faturamento, contratos sem data).

O que a base não permite calcular volta como `null` ou "não aplicado", nunca como valor inventado.

## Estrutura do projeto

```
Backend/             # API em Java (Spring Boot): login, upload, dashboard, análises e CRUD de clientes
Data/                # Serviço Python (FastAPI + pandas + scipy): trata as planilhas e faz os cálculos estatísticos (+ planilha_exemplo.xlsx fictícia)
Frontend/            # Aplicação Vue + Vite
└── src/
    ├── assets/          # Estilos globais, logos e imagens
    ├── components/       # Componentes reutilizáveis (Header, Sidebar, Topbar, Footer, cards)
    │   └── charts/        # Wrappers de gráficos (Chart.js) — Donut, Bar, Area, Scatter, BoxPlot
    ├── data/             # Dados ilustrativos da prévia na página inicial (não usados na área interna)
    ├── layouts/          # Layouts de página (área interna com Sidebar + Topbar)
    ├── plugins/          # Configuração de bibliotecas (registro do Chart.js)
    ├── router/           # Definição das rotas da aplicação
    ├── utils/            # Funções utilitárias (formatação, exportação CSV)
    └── views/            # Telas da aplicação
docs/                # Relatório e documentos das disciplinas
```

## Telas e rotas

| Tela | Rota | Descrição |
|---|---|---|
| Home | `/` | Página pública de apresentação do produto |
| Login | `/login` | Autenticação do consultor (email e senha) |
| Dashboard (Visão Geral) | `/dashboard` | KPIs, gráficos por segmento, nível e evolução das contratações, e insights |
| Clientes | `/clientes` | Lista de clientes com filtros, detalhes e exportação CSV |
| Consultores | `/consultores` | Consultores e indicadores da carteira de cada um |
| Segmentos | `/segmentos` | Distribuição de clientes, participação e faturamento médio informado por segmento |
| Serviços | `/servicos` | Serviços registrados nos contratos e frequência de contratação |
| Análises | `/analises` | Cálculos estatísticos da carteira (Python) |
| Insights | `/insights` | Riscos e oportunidades gerados durante a importação |
| Importação de Dados | `/importacao` (ou `/upload`) | Envio da planilha, erros por linha e histórico de envios |
| Qualidade dos Dados | `/qualidade` | Resultado dos envios (telemetria) e limitações da base |
| Configurações | `/configuracoes` | Nome e senha do consultor logado |

## Documentação

- [Relatório do projeto](docs/relatorio.md): testes feitos, limitações dos dados e melhorias futuras
- [Relações Humanas e Cidadania](docs/relacoes-humanas.md): divisão de tarefas, confidencialidade e LGPD

## Equipe

- Enzo Alves Turcovic
- Henrique de Paula Valim Melo
- Bruno Henrique da Silva Pereira
- Maicon Oliveira De Santana
