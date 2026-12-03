# Relações Humanas e Cidadania - DataLens

## 1. Equipe e papéis

| Integrante | Papel | Disciplinas sob responsabilidade |
|---|---|---|
| Enzo Alves Turcovic | Scrum Master e desenvolvedor | Front-end, Computação em Nuvem (deploy) e Documentação |
| Henrique de Paula Valim Melo | Product Owner e desenvolvedor | Back-end (API Java e banco) e processamento de dados (Python) |
| Bruno Henrique da Silva Pereira | Desenvolvedor | Front-end |
| Maicon Oliveira De Santana | Desenvolvedor | Front-end (componentes) |

O Product Owner prioriza o que gera valor para a empresa parceira; o Scrum Master conduz as reuniões e mantém o
quadro; os quatro integrantes formam o time de desenvolvimento. Gabrielle Júlia Andrade da Silva trancou o curso.

A autoria de cada parte foi conferida no histórico do Git (`git log` e `git blame`), que não cobre todo o trabalho das
primeiras etapas (ver [seção 3](#3-histórico-do-repositório)). O serviço Python (pasta `Data/`, que até 01/12/2026 se
chamava `Processamento/`) foi escrito inteiro por Henrique.

### Quadro Kanban

- Ferramenta: Jira, projeto `SCRUM`.
- Link de visualização: <COLAR LINK DE VISUALIZAÇÃO>

| Sprint | Período | Onde está registrada |
|---|---|---|
| Sprint 1 | até 27/08/2026 | Jira (projeto `SCRUM`) |
| Sprint 2 | 28/08/2026 a 02/10/2026 | Jira (projeto `SCRUM`) |
| Sprints 3 e 4 | depois de 02/10/2026 | Não cadastradas no Jira |

As Sprints 3 e 4 não foram cadastradas no Jira porque o professor não enviou as orientações dessas sprints. A equipe
seguiu trabalhando, e o histórico de commits é a evidência do que foi feito nelas (datas na tabela da seção 2).

### Tickets da Sprint 2

| Ticket | Tarefa | Responsável | Status no Jira | Evidência no repositório |
|---|---|---|---|---|
| SCRUM-34 | Projeto Vue 3 | Bruno | Concluído | `5ebca3a` (12/08, antes do início da sprint; ver [seção 3](#3-histórico-do-repositório)) |
| SCRUM-35 | Vue Router | Bruno | Concluído | `5ebca3a` (12/08, antes do início da sprint; ver [seção 3](#3-histórico-do-repositório)) |
| SCRUM-36 | Home pública | Enzo | Concluído | `8e4ec4d` (21/09) |
| SCRUM-37 | Login | Enzo | Concluído | `8e4ec4d` (21/09) |
| SCRUM-38 | Sidebar | Enzo | Concluído | `8e4ec4d` (21/09) |
| SCRUM-39 | Dashboard | Enzo | Concluído | `8e4ec4d` (21/09) |
| SCRUM-40 | Upload | Enzo | Concluído | `8e4ec4d` (21/09) |
| SCRUM-41 | Relatórios | Enzo | Concluído | `8e4ec4d` (21/09), tela de Análises |
| SCRUM-42 | Componentes Header e CardIndicador | Maicon | Concluído | `a13f31e` (22/09) |
| SCRUM-43 | Projeto Spring Boot | Henrique | Concluído | `37c1cba` (27/09) |
| SCRUM-44 | Back-end inicia sem erros | Henrique | Concluído | `2ebf353` a `2aef4d1` (27/09) |
| SCRUM-45 | README | Maicon | Concluído | `ad4c475` e `aef5028` (25/09) |
| SCRUM-47 | Tag/commit da entrega | Bruno | Concluído | Nenhuma tag neste repositório (conferido em 03/12/2026); pode ter ficado no repositório antigo (ver [seção 3](#3-histórico-do-repositório)) |
| SCRUM-46 | Pasta de evidências | Integrante que trancou o curso | Em andamento | Hoje concluída: prints em [`docs/prints/`](prints/), `feff143` (Henrique, 02/12) |
| SCRUM-48 | Python: pasta e teste de leitura | Henrique | Em andamento | Hoje concluída no código: pasta em `1a8f6ff` (27/09), leitura e testes em `5231d9f` (09/11) |

## 2. Divisão de tarefas

Responsáveis e datas tirados do histórico de commits deste repositório. "Entregue em" é a data dos commits principais
de cada tarefa. Nas tarefas das primeiras etapas, a data e o volume de commits podem não refletir todo o trabalho
feito (ver [seção 3](#3-histórico-do-repositório)).

| Tarefa | Responsável | Entregue em | Status |
|---|---|---|---|
| Estrutura inicial do front (Vue 3, Vite, Router) | Bruno | 12/08/2026 | Concluído |
| Componentes Header e CardIndicador | Maicon | 22/09/2026 | Concluído |
| Modelo de dados e migrações do banco (Flyway) | Henrique | 27/09/2026 (entidades) e 09/11/2026 (Flyway) | Concluído |
| Login do consultor (Spring Security + JWT) | Henrique (API e integração), Enzo (tela) | 21/09/2026 (tela) e 09/11/2026 (API) | Concluído |
| Upload da planilha e telemetria dos envios | Henrique (API e integração), Enzo (tela e estado no Pinia) | 21/09/2026, 09/11/2026 e 03/12/2026 | Concluído |
| Leitura, validação e padronização da planilha (Python) | Henrique | 09/11/2026 | Concluído |
| Geração de insights (Python) | Henrique | 09/11/2026 | Concluído |
| Cálculos estatísticos e testes de hipótese (Python) | Henrique | 01/12/2026 | Concluído |
| Endpoints do dashboard e CRUD de clientes (Java) | Henrique | 09/11/2026 (dashboard) e 01/12/2026 (CRUD) | Concluído |
| Telas: Home, Login, Dashboard, Importação | Enzo, com Bruno e Maicon na Home | 21/09/2026 (estilo da Home em 03/12/2026) | Concluído |
| Telas: Clientes, Consultores, Qualidade dos Dados, Configurações | Bruno, com Henrique em Clientes | 30/11/2026 e 01/12/2026 | Concluído |
| Telas: Segmentos, Serviços, Insights | Bruno | 02/12/2026 | Concluído |
| Tela de Análises e gráficos estatísticos | Enzo (tela), Henrique (estatística e gráficos) | 21/09/2026 e 01/12/2026 | Concluído |
| Cadastro de consultores (tela e `POST /api/consultores`) | Bruno | 03/12/2026 | Concluído |
| Banco na nuvem e publicação do sistema | Enzo | 03/12/2026 (configuração e guia de deploy) | Em andamento: serviços na nuvem ainda não criados |
| Testes automatizados (Java e Python) | Henrique, com Enzo nos testes da rota de saúde | 27/09/2026 a 03/12/2026 | Concluído (62 em Java, 44 em Python) |
| Documentação e apresentação | Enzo, com Henrique (relatório e LGPD) e Maicon (README) | 25/09/2026 a 03/12/2026 | Documentação concluída; apresentação em 03/12/2026 |

## 3. Histórico do repositório

- **Repositório recriado.** O projeto começou em outro repositório. Um integrante fez commits sem querer estando
  logado na conta Git de outra pessoa, de fora da equipe, e ela passou a aparecer como colaboradora. Para corrigir, a
  equipe excluiu aquele repositório e criou este (`henriqueVMdev/DataLens`) a partir do código existente. Por isso,
  parte do histórico das primeiras etapas não aparece aqui.
- **O `git log` subestima a fase inicial.** O trabalho anterior de Enzo, Bruno e Maicon está registrado aqui em menos
  commits do que foi feito. A evidência dessa fase são as Sprints 1 e 2 no Jira (seção 1).
- **Linhas por autor não medem contribuição.** A contagem inclui `package-lock.json` e outros arquivos gerados, então
  não serve para comparar o trabalho de cada integrante.

## 4. Confidencialidade dos dados da empresa parceira

- Os dados da carteira de clientes da empresa parceira são confidenciais e usados só para fins acadêmicos, dentro deste projeto.
- A planilha real não entra no repositório. Seeds, testes, exemplos e prints usam apenas dados fictícios
  (`Data/planilha_exemplo.xlsx` e os consultores de teste com email `@exemplo.com`).
- O nome da empresa não aparece no README nem nos dados de teste até a equipe confirmar com ela se pode ser divulgado.
- Senhas do banco e o segredo dos tokens ficam em variáveis de ambiente (`.env`), que não são versionadas. O
  repositório só traz o `.env.example`, sem valores reais.

## 5. Reflexão sobre privacidade e proteção de dados (LGPD)

A Lei Geral de Proteção de Dados (Lei nº 13.709/2018) protege os dados pessoais, ou seja, informações ligadas a uma
pessoa natural identificada ou identificável. No DataLens, isso envolve duas situações diferentes:

- **Dados dos consultores** (nome, email e senha) são dados pessoais e estão sob a LGPD.
- **Dados dos clientes da carteira** são, em geral, de empresas (código, segmento, faturamento, serviços contratados).
  Dados de pessoa jurídica não são dados pessoais para a LGPD, mas são informação comercial sensível para a empresa
  parceira e merecem o mesmo cuidado. Se a planilha trouxer o nome de uma pessoa (por exemplo, um empresário
  individual ou um contato), esse dado passa a ser pessoal.

Como alguns princípios da lei (art. 6º) aparecem no sistema:

| Princípio | Como o sistema trata |
|---|---|
| Finalidade | Os dados servem só para a análise da carteira, que é o objetivo combinado com a empresa. |
| Necessidade | O sistema lê apenas as colunas que usa nas análises; colunas extras da planilha são ignoradas. |
| Qualidade dos dados | Problemas da planilha são reportados e nunca corrigidos com valor inventado. |
| Transparência | As telas mostram as limitações da base (dados faltando, faixa convertida no ponto médio). |
| Segurança | Senha guardada só como hash BCrypt e nunca devolvida pela API; acesso por login com token; erros não expõem detalhes internos; credenciais fora do código. |
| Prevenção | Cada envio de planilha fica registrado (quem enviou, quando, qual arquivo e o resultado) para auditoria. |

O que ainda depende de decisão com a empresa: por quanto tempo os dados ficam guardados depois do projeto e quem pode
acessá-los. A equipe deve combinar isso antes de usar a planilha real.
