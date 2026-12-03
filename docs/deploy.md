# Guia de deploy: DataLens na nuvem

Ordem: **banco → Python → API Java → front na Vercel → CORS → teste final**. Cada passo usa o endereço criado no
anterior. Tudo cabe nos planos gratuitos. Nenhuma senha vai para o repositório: os valores são digitados só nos
painéis.

| Parte | Provedor | Plano |
|---|---|---|
| Banco PostgreSQL | Neon (ou Azure Database for PostgreSQL) | Free |
| Serviço Python | Render, Web Service com Docker | Free |
| API Java | Render, Web Service com Docker | Free |
| Front-end | Vercel | Hobby |

## 1. Banco (Neon)

1. Em [neon.tech](https://neon.tech), crie um projeto (PostgreSQL 17, região **AWS US East 1 (N. Virginia)**, a mesma
   do Render).
2. Em **Connect**, desligue a opção **Connection pooling** e anote host, banco, usuário e senha. Use o host **sem**
   `-pooler`: o Flyway e o Hibernate precisam de conexão direta.
3. Não é preciso criar tabelas: a API cria tudo com o Flyway na primeira subida, incluindo os consultores fictícios da
   demonstração.

Alternativa Azure: o servidor `data-lens.postgres.database.azure.com` já citado no README também serve. Nesse caso,
libere no firewall do Azure os IPs de saída do serviço da API no Render (painel do serviço > **Connect** > **Outbound**).

## 2. Serviço Python (Render)

Atalho: **New > Blueprint** com o repositório cria os dois serviços do Render de uma vez a partir do `render.yaml`
(passos 2 e 3). Para criar à mão:

1. **New > Web Service**, conecte o repositório do GitHub.
2. **Root Directory**: `Data` · **Runtime**: Docker (usa `Data/Dockerfile`) · **Instance type**: Free.
3. Variáveis de ambiente: nenhuma. O Render injeta `PORT` e o Dockerfile já usa essa porta.
4. **Health Check Path**: `/saude`.
5. Teste: `https://<servico-python>.onrender.com/saude` deve responder `{"status":"ok"}`. A documentação interativa fica
   em `/docs`.

## 3. API Java (Render)

1. **New > Web Service**, mesmo repositório.
2. **Root Directory**: `Backend` · **Runtime**: Docker (usa `Backend/Dockerfile`) · **Instance type**: Free.
3. Variáveis de ambiente:

| Variável | Valor |
|---|---|
| `DB_HOST` | host do Neon (sem `-pooler`) |
| `DB_PORT` | `5432` |
| `DB_NAME` | nome do banco no Neon (normalmente `neondb`) |
| `DB_USER` | usuário do Neon |
| `DB_PASSWORD` | senha do Neon |
| `DB_SSLMODE` | `require` |
| `JWT_SEGREDO` | texto aleatório com 32+ caracteres (`openssl rand -base64 48`) |
| `PROCESSAMENTO_URL` | URL do passo 2, sem barra no final |
| `CORS_ORIGENS` | por enquanto `http://localhost:5173`; trocado no passo 5 |

**Não** defina `FLYWAY_LOCATIONS`: sem ela, o seed cria os consultores fictícios usados no login da apresentação
(`ana.souza@exemplo.com` / `datalens123`).

4. **Health Check Path**: `/api/saude`.
5. Teste: `https://<api>.onrender.com/api/saude` deve responder `{"status":"ok","servico":"datalens-api"}`. O primeiro
   build demora alguns minutos (Maven baixa as dependências).

## 4. Front-end (Vercel)

1. Em [vercel.com](https://vercel.com), **Add New > Project** e importe o repositório.
2. **Root Directory**: `Frontend` · **Framework Preset**: Vite (build `npm run build`, saída `dist`).
3. Variável de ambiente: `VITE_API_URL` = `https://<api>.onrender.com/api` (com `/api`, sem barra no final).
4. **Deploy**. O `Frontend/vercel.json` faz a Vercel devolver o `index.html` em qualquer rota, então F5 em `/dashboard`
   não dá 404.

Se mudar `VITE_API_URL` depois, faça **Redeploy**: a variável é lida na hora do build.

## 5. CORS

No serviço da API no Render, troque `CORS_ORIGENS` pelo domínio da Vercel, **sem barra no final**
(ex.: `https://datalens.vercel.app`). Para aceitar também o front local, separe por vírgula:
`https://datalens.vercel.app,http://localhost:5173`. Salvar a variável reinicia o serviço.

Sintoma de CORS errado: o login mostra "Não foi possível conectar ao servidor." e o console do navegador fala em
`Access-Control-Allow-Origin`.

## 6. Teste final

1. Abra o link da Vercel e entre com `ana.souza@exemplo.com` / `datalens123`.
2. Vá em **Importação de Dados** e envie `Data/planilha_exemplo.xlsx`.
3. Resultado esperado: "Importação concluída · 7 registros processados".
4. Clique em **Ver Dashboard**: 6 clientes, gráficos por nível e segmento e os insights da planilha.

## Antes da apresentação

O plano gratuito do Render **desliga o serviço após 15 minutos sem uso**, e ele leva cerca de um minuto para voltar.
Uns 5 minutos antes de apresentar, abra os dois links de saúde (Python `/saude` e API `/api/saude`) e espere os dois
responderem. Depois disso, faça um login de teste.

## Onde olhar se algo falhar

| Sintoma | Onde olhar |
|---|---|
| API não sobe | Render > serviço da API > **Logs** (erro de conexão com o banco = conferir `DB_*` e `DB_SSLMODE`) |
| Upload responde 503 | `PROCESSAMENTO_URL` errada ou o Python dormindo: abra `/saude` do Python |
| Login dá "Não foi possível conectar" | `VITE_API_URL` na Vercel ou `CORS_ORIGENS` na API |
| F5 em uma tela dá 404 | conferir se o Root Directory da Vercel é `Frontend` (onde está o `vercel.json`) |
