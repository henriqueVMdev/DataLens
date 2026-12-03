# Relatório do projeto — DataLens

Resumo dos testes feitos, das limitações dos dados e das melhorias que ficam para depois.

## 1. O que o sistema faz

1. O consultor faz login e envia a planilha da carteira de clientes (`.xlsx`, `.xls` ou `.csv`, até 50 MB).
2. A API Java repassa o arquivo ao serviço Python, que lê, valida e padroniza os dados.
3. Se houver qualquer problema, nada é gravado e a tela mostra a lista de problemas (linha, campo, valor original e
   sugestão quando houver).
4. Se a planilha estiver correta, a API grava clientes, serviços e contratos no PostgreSQL e substitui os insights.
5. Todo envio gera um registro de telemetria (`SUCESSO`, `FALHA_VALIDACAO`, `FALHA_PROCESSAMENTO` ou `FALHA_GRAVACAO`).
6. O dashboard, a tela de Análises e a de Qualidade dos Dados leem o que foi gravado.

### Regras de tratamento

| Regra | Onde fica |
|---|---|
| Colunas obrigatórias: consultor, cliente (código), segmento, faturamento e serviços | `Data/app/processamento.py` |
| Cabeçalho comparado sem acento e sem caixa, com variações de nome aceitas | `Data/app/processamento.py` |
| Segmento padronizado por mapa de equivalências ("IND.", "Industria" → "Indústria"); grafia desconhecida vira problema com sugestão | `Data/app/padronizacao.py` |
| Faturamento aceita valor ou faixa; faixa vira o ponto médio | `Data/app/padronizacao.py` |
| Nível calculado pelo faturamento: A ≥ R$ 150 mil, B ≥ R$ 70 mil, C abaixo disso | `Data/app/padronizacao.py` |
| Vários serviços na mesma célula (`,` `;` `/` `|`) ou um serviço por linha repetindo o cliente | `Data/app/padronizacao.py` |
| Campo obrigatório em branco é erro e nunca é preenchido com valor inventado | `Data/app/processamento.py` |
| Consultor da planilha precisa existir no banco (por nome ou email) | `Backend/.../service/GravacaoPlanilhaService.java` |

## 2. Testes realizados

Todos os testes usam dados fictícios. Comandos: `./mvnw test` (pasta `Backend`) e `.venv/bin/pytest` (pasta `Data`).

### Serviço Python — 44 testes

| Arquivo | Testes | O que cobre |
|---|---|---|
| `test_padronizacao.py` | 19 | Grafias de segmento, conversão de faturamento (valor e faixa), cálculo do nível, separação de serviços |
| `test_processamento.py` | 12 | Planilha válida, coluna faltando, problemas acumulados de todas as linhas, um serviço por linha, cliente com dados divergentes, CSV, formato não aceito, arquivo corrompido, cadastro avulso de cliente |
| `test_analise.py` | 11 | Média, mediana, desvio padrão, quartis, proporções, histograma, Shapiro-Wilk, qui-quadrado e Spearman com resultado calculado à mão; base pequena e vazia |
| `test_insights.py` | 2 | As três regras de insight e carteira que não gera nenhum |

### API Java — 63 testes

| Classe | Testes | O que cobre |
|---|---|---|
| `ImportacaoServiceTest` | 8 | Planilha válida, problemas que não gravam nada, consultor não cadastrado, Python fora do ar, formato, arquivo vazio ou ilegível, coluna faltando, telemetria de cada caso |
| `GravacaoPlanilhaServiceTest` | 3 | Gravação de clientes, contratos e serviços; reenvio sem duplicar cliente; troca dos insights |
| `AgregacoesDashboardTest` | 8 | Contagens por segmento e nível, evolução por mês e KPIs, com resultado esperado calculado à mão |
| `ClienteServiceTest` | 7 | Cadastro com valores padronizados pelo Python, código duplicado, dado inválido, consultor e cliente inexistentes, atualização |
| `ExclusaoClienteTest` | 1 | Exclusão do cliente apaga contratos e insights junto |
| `PerfilServiceTest` | 8 | Troca de nome e senha (senha atual, tamanho mínimo, limite do BCrypt) |
| `AutenticacaoServiceTest` | 4 | Login válido gera token; senha errada e email inexistente dão 401; segredo JWT curto impede a subida |
| `SegurancaConfigTest` | 8 | Login, acesso com token, CORS e saúde pública (`GET /saude`) |
| `TratadorDeErrosTest` | 7 | Erros em português, erro inesperado sem detalhes internos, exceções próprias |
| `InsightTest`, `RegrasModelTest` | 7 | Herança do Insight, status do cliente, ticket médio e meta do consultor |
| `AnaliseServiceTest`, `DatalensApplicationTests` | 2 | Envio da carteira ao Python e subida da aplicação |

### Teste ponta a ponta

Feito com PostgreSQL em container, serviço Python e API rodando juntos:

- login e chamadas sob o prefixo `/api`;
- planilha sem uma coluna obrigatória → 400 e telemetria `FALHA_VALIDACAO`;
- `Data/planilha_exemplo.xlsx` → `SUCESSO` e dados no dashboard;
- cadastro, edição e exclusão de cliente pela API (201, 409 com código repetido, 400 com segmento inválido, 204 na exclusão);
- CORS liberado só para a origem configurada.

### Teste no navegador e layout responsivo

Feito no Chrome com o sistema completo rodando:

- login pelo formulário leva ao dashboard; senha errada mostra "Email ou senha inválidos.";
- envio de `Data/planilha_exemplo.xlsx` pela tela de Importação: "Importação concluída · 7 registros processados";
- seis telas abertas em duas larguras, desktop (1440 px) e celular (390 px): nenhuma gera rolagem horizontal na
  página (no celular, as tabelas largas rolam dentro do próprio quadro) e o console não mostra erros.

Prints em [`docs/prints/`](prints/): `desktop-*.png` e `celular-*.png` para Dashboard, Clientes, Análises,
Importação, Qualidade dos Dados e Consultores.

### Teste com a configuração de produção (03/12/2026)

Antes do deploy, o sistema foi rodado localmente do mesmo jeito que roda na nuvem: Python e API recebendo a porta pela
variável `PORT`, front gerado com `npm run build` e `VITE_API_URL` apontando para a API em outra origem (CORS de
verdade), e um PostgreSQL vazio. Resultado, no Chrome:

- o Flyway criou as tabelas e os consultores fictícios; `/saude` e `/api/saude` responderam sem token;
- sem login, `/dashboard` levou ao login; o login gravou a sessão e um F5 não deslogou;
- `Data/planilha_exemplo.xlsx` foi importada (7 registros) e o dashboard mostrou 6 clientes, 9 contratos e os insights;
- o resultado da importação continuou na tela depois de trocar de página (estado no Pinia);
- `/relatorios` abriu a tela de Análises; trocar o nome em Configurações atualizou o menu na hora;
- encerrar a sessão limpou o navegador; nenhum erro no console.

## 3. Decisões técnicas

### Python como serviço HTTP, e não via `ProcessBuilder`

O enunciado de Back-end sugere chamar o script Python a partir do Java com `ProcessBuilder`. A parte de Nuvem do mesmo
enunciado trata o Python como um microsserviço separado da API. A equipe seguiu esta segunda forma: o Python roda
como serviço FastAPI e a API Java o chama por HTTP.

| Rota do Python | Quem chama | Para quê |
|---|---|---|
| `POST /processar` | Upload da planilha | Ler, validar, padronizar e gerar os insights |
| `POST /padronizar-cliente` | Cadastro e edição de cliente | Aplicar as mesmas regras do upload a um cliente avulso |
| `POST /analisar` | Tela de Análises | Cálculos estatísticos da carteira |
| `GET /saude` | Monitoramento | Saber se o serviço está no ar |

O que essa escolha permite no projeto:

- **Cada parte com o seu ambiente.** O Python roda no próprio container (`processamento` no `docker-compose.yml`), então
  o container da API não precisa ter Python e bibliotecas instalados.
- **Contrato claro.** Java e Python trocam JSON; o Java não reimplementa nenhuma regra de leitura ou cálculo.
- **Testes separados.** As regras de dados têm 44 testes próprios em Python, sem depender da API.
- **Falha visível.** Se o Python estiver fora do ar, a API responde 503 com mensagem em português e o envio fica
  registrado na telemetria como `FALHA_PROCESSAMENTO`.

### Consumo da API no front com axios

As telas chamam a API por `Frontend/src/services/api.js`, que usa axios: envia o token em toda requisição, mostra o
progresso do upload e transforma qualquer erro em mensagem amigável em português. Token expirado leva de volta ao login.

### Estado global com Pinia

A sessão do consultor (`stores/sessao.js`: token, id e nome) e a importação em andamento (`stores/upload.js`: arquivo,
etapa, progresso e resultado) ficam em stores do Pinia. O guard das rotas, o `api.js`, o menu e as telas leem a mesma
store, então trocar o nome em Configurações atualiza o menu na hora, e o resultado do último envio não se perde ao
trocar de tela. A sessão continua salva no navegador (chave `datalens:sessao`) para sobreviver ao F5.

## 4. Limitações dos dados

- **Planilha real ainda não recebida.** O formato aceito foi definido com base na descrição da demanda e na planilha
  fictícia `Data/planilha_exemplo.xlsx`. Nomes de coluna, formato das faixas e separadores de serviço devem ser
  conferidos quando a planilha de exemplo da empresa chegar.
- **Faixa de faturamento.** Quando a planilha traz uma faixa, o sistema guarda o ponto médio. Médias, quartis e o
  nível A/B/C desses clientes são aproximações.
- **Data de contratação.** É opcional. Contratos sem data ficam fora do gráfico de evolução, e o dashboard e a tela de
  Qualidade dos Dados informam quantos são.
- **Planilha recusada inteira.** Um único problema impede a gravação do arquivo todo, para não deixar a base pela metade.
  Os problemas aparecem na tela de Importação no momento do envio e não ficam salvos.
- **Regras de insight provisórias.** As três regras (`Data/app/insights.py`) e o limite de 40% para concentração em um
  segmento ainda precisam ser validados com a empresa.
- **Base pequena.** Com poucos clientes, alguns testes estatísticos não são aplicados ou vêm com aviso (regra de
  Cochran no qui-quadrado). O sistema mostra o motivo em vez de inventar um resultado.
- **Valores em dinheiro** são gravados como `numeric(15,2)` (BigDecimal no Java).

## 5. Melhorias futuras

- Conferir as regras de leitura com a planilha real e ajustar o mapa de equivalências de segmento.
- Validar com a empresa as regras de insight e os cortes do nível A/B/C.
- Publicação na nuvem: configuração pronta e passo a passo em [`deploy.md`](deploy.md) (Vercel, Render e Neon, só
  planos gratuitos). Para uso real, um plano pago no Render evitaria que a API "durma" sem uso.
- Separar o seed de demonstração do ambiente real (`FLYWAY_LOCATIONS=classpath:db/migration`) e criar os consultores
  verdadeiros por uma tela de administração.
