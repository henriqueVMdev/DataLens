# PROGRESS - DataLens

Última atualização: 03/12/2026 · por Enzo Alves Turcovic · ajustes finais do front, ticket médio e tag `v1.0-final`, direto na `main`

## Como usar este arquivo

- Leia antes de começar. Ao terminar, atualize as seções abaixo e a linha "Última atualização".
- Marque [x] só o que foi testado funcionando. Item feito pela metade fica [ ] com nota.

## Links do sistema publicado

Publicado em 03/12/2026. Passo a passo em [`docs/deploy.md`](docs/deploy.md); os mesmos links estão na seção
"Sistema publicado" do README.

- Front (Vercel): https://datalens-azure.vercel.app
- API Java (Render): https://datalens-api-wmh6.onrender.com/api (saúde: `/api/saude`)
- Python (Render): https://datalens-processamento.onrender.com (saúde: `/saude`, docs: `/docs`)
- Banco: PostgreSQL no Neon (AWS US East 1)
- Login da demo: `ana.souza@exemplo.com` / `datalens123` (consultor fictício do seed)

## Status por parte

### Front-end

- [x] Tela de envio da planilha com validação de extensão e tamanho (crítico: tela de envio)
- [x] Dashboard responsivo com indicadores e gráficos vindos da API (crítico: dashboard)
- [x] Telas de Clientes, Consultores, Segmentos, Serviços, Análises, Insights, Qualidade, Configurações
- [x] Cadastro de consultores na tela de Consultores (botão "Novo consultor"), testado no navegador: cadastro, email
  repetido e login do consultor novo
- [x] Rotas privadas protegidas por guard; alias `/relatorios` para Análises (pedido da Sprint 2)
- [x] Pinia: `stores/sessao.js` (token, id, nome; login, sair, atualizar) e `stores/upload.js` (aulas 7 e 9)
- [x] `VITE_API_URL` para apontar à API publicada; `vercel.json` com rewrite de SPA (F5 não dá 404)
- [x] Ajustes visuais de 03/12/2026: menu lateral na altura toda da tela, selo de nível de Clientes numa linha (estilo de
  Análises), "Consultor" sem o id em Configurações, títulos iguais ao menu ("Visão Geral", "Importação de Dados"),
  topo sem a busca e o sino que não funcionavam, sem a coluna de situação da meta (testado no site publicado)
- [x] `npm run build` sem erros

### Back-end

- [x] Recebe e valida a planilha (`POST /api/importacoes`), grava no banco (crítico: back)
- [x] Login JWT, CRUD de clientes, dashboard, análises, consultores, perfil
- [x] `POST /api/consultores` (cadastro, exige token): 201, 409 com email repetido, 401 sem token, testado de ponta a ponta
- [ ] Teste automatizado do cadastro de consultores (`ConsultorCadastroService`): ainda não existe no `./mvnw test`
- [x] Exceções próprias com mensagens em português; CORS por `CORS_ORIGENS`
- [x] `GET /api/saude` público, com teste
- [x] Porta lida de `PORT` (Render); heap da JVM ajustado ao plano gratuito
- [x] Ticket médio do consultor = faturamento médio dos clientes da carteira (antes dependia do valor do contrato,
  que a planilha não traz, e ficava sempre vazio); conferido no site publicado com a `planilha_exemplo.xlsx`
- [ ] Situação da meta: a meta existe no cadastro, mas não há como avaliá-la sem o valor dos contratos; a coluna saiu
  das telas e o campo "Meta (R$)" do cadastro continua
- [x] 63 testes passando (`./mvnw test`, H2 em memória)

### Python

- [x] Padronização da planilha, insights e estatística (`/processar`, `/padronizar-cliente`, `/analisar`, `/saude`) (crítico: dados)
- [x] Porta lida de `PORT` no Dockerfile
- [x] 44 testes passando (`pytest`)

### Banco

- [x] Schema pelo Flyway (`V1__`, `V2__`) e seed fictício em `db/seed`
- [x] `DB_SSLMODE=require` documentado para nuvem
- [x] Banco na nuvem: Neon (AWS US East 1); o login do consultor do seed funciona pela API publicada

### Deploy

- [x] Dockerfiles do Python e da API prontos para o Render
- [x] `render.yaml` (Blueprint) com os dois serviços e as variáveis sem valor
- [x] Guia [`docs/deploy.md`](docs/deploy.md)
- [x] Fluxo completo testado localmente com a configuração de produção (ver `docs/relatorio.md`)
- [x] Serviços no Render, front na Vercel (deploy pela CLI, `VITE_API_URL` no projeto) e CORS ajustado. Testado em
  03/12/2026 no Chrome pelo site publicado: guard leva ao login, login leva ao dashboard, F5 mantém a sessão,
  `/relatorios` abre Análises, sem erros no console (crítico: fluxo completo publicado)
- [x] Importação da planilha no sistema publicado: `planilha_exemplo.xlsx` → "7 registros processados", dashboard e
  análises ok (testado pela equipe em 03/12/2026)
- [ ] Deploy automático da Vercel a cada push: o repositório não foi conectado (a conta da Vercel não tem acesso ao
  `henriqueVMdev/DataLens`); novos deploys saem por `npx vercel --prod` na pasta `Frontend`

### Documentação da disciplina

- [x] README com instruções, endpoints, diagrama de classes (correção da Sprint 1) e links
- [x] [`docs/relatorio.md`](docs/relatorio.md): testes, decisões, limitações e melhorias
- [x] [`docs/computacao-nuvem.md`](docs/computacao-nuvem.md) (desejável: nuvem)
- [x] [`docs/automacao-industrial.md`](docs/automacao-industrial.md) (desejável: automação)
- [x] [`docs/relacoes-humanas.md`](docs/relacoes-humanas.md): papéis, Kanban no Jira, tickets da Sprint 2 e divisão de
  tarefas conferida no histórico do Git, e seção "Histórico do repositório" explicando o repositório recriado
  (crítico: divisão de tarefas)
- [ ] Link de visualização do Jira no `docs/relacoes-humanas.md`: ainda `<COLAR LINK DE VISUALIZAÇÃO>`

## Pendências que só humanos resolvem

- Planilhas de exemplo com erro para a apresentação (`planilha_demo_insights.xlsx` e `planilha_teste_validacao.xlsx`):
  sumiram de `docs/` antes da conferência. Se forem fictícias, colocar em `Data/exemplos/` e versionar.
- Abrir os links de saúde uns 5 minutos antes da apresentação (o Render gratuito dorme).
- Colar o link de visualização do Jira em `docs/relacoes-humanas.md`.
- Se houver print do histórico do repositório antigo, salvar em `docs/prints/` e citar na seção 3 de
  `docs/relacoes-humanas.md`.

## Como rodar localmente

1. Banco: `cd Backend && cp .env.example .env` (preencha) e `docker compose up -d postgres`.
2. Python: `cd Data`, crie o `.venv`, `pip install -r requirements.txt`, `uvicorn app.main:app --port 8000`.
3. API: `cd Backend && ./mvnw spring-boot:run` com as variáveis do `.env` (no Windows, `run-local.ps1`).
4. Front: `cd Frontend && npm install && npm run dev` (abre em `http://localhost:5173`).
5. Detalhes e alternativas no [README](README.md#como-executar).

## Variáveis de ambiente por serviço

Só nomes. Valores ficam no `.env` local (não versionado) ou no painel do provedor.

| Serviço | Variável | Para que serve |
|---|---|---|
| API Java | `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | Conexão com o PostgreSQL |
| API Java | `DB_SSLMODE` | `prefer` local, `require` em nuvem |
| API Java | `JWT_SEGREDO` | Assina os tokens de login (mínimo 32 caracteres) |
| API Java | `PROCESSAMENTO_URL` | Endereço do serviço Python |
| API Java | `CORS_ORIGENS` | Domínios do front que podem chamar a API |
| API Java | `FLYWAY_LOCATIONS` | Não definir na demo (sem ela, o seed cria os consultores fictícios) |
| API Java e Python | `PORT` | Porta do servidor; o Render define sozinho |
| Front (Vercel) | `VITE_API_URL` | URL pública da API, incluindo `/api` |

## Histórico de sessões

- 03/12/2026 · Enzo Alves Turcovic · branch `feat/finalizacao-deploy`: `.gitattributes`, front pronto para a Vercel
  (`VITE_API_URL`, `vercel.json`), Pinia, `/api/saude`, porta por `PORT`, `render.yaml`, guia de deploy, docs de
  nuvem e automação, diagrama de classes, alias `/relatorios`. Testes: Java 62/62, Python 44/44, build ok, fluxo
  completo testado no Chrome. Merge na `main`: PR #2, commit `b4271ac`.
- 03/12/2026 · Enzo Alves Turcovic · merge de `origin/main` (`de03c66`, cadastro de consultores e Home) na branch
  `feat/finalizacao-deploy`, commit `714ccfd`, sem conflitos. Corrigida a acentuação de um comentário no
  `CarteiraController`. Testes: Java 62/62, Python 44/44, build ok; cadastro de consultores testado no Chrome.
- 03/12/2026 · Enzo Alves Turcovic · `main`: `docs/relacoes-humanas.md` preenchido (papéis, Jira, tickets da Sprint 2,
  Sprints 3 e 4 fora do Jira com o histórico de commits como evidência, divisão de tarefas conferida no `git log`).
  Gabrielle trancou o curso e não entra na equipe. Falta só o link do Jira.
- 03/12/2026 · Enzo Alves Turcovic · `main`: seção "Histórico do repositório" em `docs/relacoes-humanas.md` (repositório
  antigo excluído e recriado, `git log` subestima a fase inicial, linhas por autor não medem contribuição); notas das
  tabelas passam a citar essa seção.
- 03/12/2026 · Enzo Alves Turcovic · `main`: front publicado na Vercel pela CLI (https://datalens-azure.vercel.app),
  `VITE_API_URL` salvo no projeto, `CORS_ORIGENS` ajustado no Render. CORS e login testados pela API (200) e no Chrome
  pelo site publicado (5/5). `.vercel` no `.gitignore`. Links no README e acima.
- 03/12/2026 · Enzo Alves Turcovic · `main`: ajustes do front (menu lateral, selo de nível, "Consultor" sem id,
  títulos iguais ao menu, topo sem busca e sino, sem coluna de meta) e ticket médio pelo faturamento da carteira.
  Testes: Java 63/63, Python 44/44, build ok. Front republicado na Vercel e API no Render; testado no site publicado
  (login, Visão Geral, Clientes, Consultores, Importação e Configurações). Banco registrado: Neon (AWS US East 1).
  Tag da entrega: `v1.0-final`.
