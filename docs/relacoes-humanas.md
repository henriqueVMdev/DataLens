# Relações Humanas e Cidadania — DataLens

## 1. Equipe e papéis

| Integrante | Papel | Disciplinas sob responsabilidade |
|---|---|---|
| Enzo Alves Turcovic | [A PREENCHER] | [A PREENCHER] |
| Henrique de Paula Valim Melo | [A PREENCHER] | [A PREENCHER] |
| Bruno Henrique da Silva Pereira | [A PREENCHER] | [A PREENCHER] |
| Maicon Oliveira De Santana | [A PREENCHER] | [A PREENCHER] |

Papéis previstos: Product Owner (prioriza o que gera valor para a empresa parceira), Scrum Master (conduz as reuniões
e mantém o quadro) e time de desenvolvimento (todos).

Quadro Kanban (Backlog, A Fazer, Em Andamento, Concluído): [A PREENCHER — link do GitHub Projects ou Trello]

## 2. Divisão de tarefas

As tarefas abaixo são as entregas que existem no repositório. Responsável, prazo e status devem ser preenchidos pela equipe.

| Tarefa | Responsável | Prazo | Status |
|---|---|---|---|
| Modelo de dados e migrações do banco (Flyway) | [A PREENCHER] | [A PREENCHER] | [A PREENCHER] |
| Login do consultor (Spring Security + JWT) | [A PREENCHER] | [A PREENCHER] | [A PREENCHER] |
| Upload da planilha e telemetria dos envios | [A PREENCHER] | [A PREENCHER] | [A PREENCHER] |
| Leitura, validação e padronização da planilha (Python) | [A PREENCHER] | [A PREENCHER] | [A PREENCHER] |
| Geração de insights (Python) | [A PREENCHER] | [A PREENCHER] | [A PREENCHER] |
| Cálculos estatísticos e testes de hipótese (Python) | [A PREENCHER] | [A PREENCHER] | [A PREENCHER] |
| Endpoints do dashboard e CRUD de clientes (Java) | [A PREENCHER] | [A PREENCHER] | [A PREENCHER] |
| Telas: Home, Login, Dashboard, Importação | [A PREENCHER] | [A PREENCHER] | [A PREENCHER] |
| Telas: Clientes, Consultores, Análises, Qualidade dos Dados, Configurações | [A PREENCHER] | [A PREENCHER] | [A PREENCHER] |
| Banco na nuvem e publicação do sistema | [A PREENCHER] | [A PREENCHER] | [A PREENCHER] |
| Testes automatizados (Java e Python) | [A PREENCHER] | [A PREENCHER] | [A PREENCHER] |
| Documentação e apresentação | [A PREENCHER] | [A PREENCHER] | [A PREENCHER] |

## 3. Confidencialidade dos dados da empresa parceira

- Os dados da carteira de clientes da empresa parceira são confidenciais e usados só para fins acadêmicos, dentro deste projeto.
- A planilha real não entra no repositório. Seeds, testes, exemplos e prints usam apenas dados fictícios
  (`Data/planilha_exemplo.xlsx` e os consultores de teste com email `@exemplo.com`).
- O nome da empresa não aparece no README nem nos dados de teste até a equipe confirmar com ela se pode ser divulgado.
- Senhas do banco e o segredo dos tokens ficam em variáveis de ambiente (`.env`), que não são versionadas. O
  repositório só traz o `.env.example`, sem valores reais.

## 4. Reflexão sobre privacidade e proteção de dados (LGPD)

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
