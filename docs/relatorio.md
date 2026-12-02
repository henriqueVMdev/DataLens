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

### API Java — 60 testes

| Classe | Testes | O que cobre |
|---|---|---|
| `ImportacaoServiceTest` | 8 | Planilha válida, problemas que não gravam nada, consultor não cadastrado, Python fora do ar, formato, arquivo vazio ou ilegível, coluna faltando, telemetria de cada caso |
| `GravacaoPlanilhaServiceTest` | 3 | Gravação de clientes, contratos e serviços; reenvio sem duplicar cliente; troca dos insights |
| `AgregacoesDashboardTest` | 8 | Contagens por segmento e nível, evolução por mês e KPIs, com resultado esperado calculado à mão |
| `ClienteServiceTest` | 7 | Cadastro com valores padronizados pelo Python, código duplicado, dado inválido, consultor e cliente inexistentes, atualização |
| `ExclusaoClienteTest` | 1 | Exclusão do cliente apaga contratos e insights junto |
| `PerfilServiceTest` | 8 | Troca de nome e senha (senha atual, tamanho mínimo, limite do BCrypt) |
| `AutenticacaoServiceTest` | 4 | Login válido gera token; senha errada e email inexistente dão 401; segredo JWT curto impede a subida |
| `SegurancaConfigTest` | 6 | Login, acesso com token e CORS |
| `TratadorDeErrosTest` | 7 | Erros em português, erro inesperado sem detalhes internos, exceções próprias |
| `InsightTest`, `RegrasModelTest` | 6 | Herança do Insight, status do cliente e meta do consultor |
| `AnaliseServiceTest`, `DatalensApplicationTests` | 2 | Envio da carteira ao Python e subida da aplicação |

### Teste ponta a ponta

Feito com PostgreSQL em container, serviço Python e API rodando juntos:

- login e chamadas sob o prefixo `/api`;
- planilha sem uma coluna obrigatória → 400 e telemetria `FALHA_VALIDACAO`;
- `Data/planilha_exemplo.xlsx` → `SUCESSO` e dados no dashboard;
- cadastro, edição e exclusão de cliente pela API (201, 409 com código repetido, 400 com segmento inválido, 204 na exclusão);
- CORS liberado só para a origem configurada.

## 3. Limitações dos dados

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

## 4. Melhorias futuras

- Conferir as regras de leitura com a planilha real e ajustar o mapa de equivalências de segmento.
- Validar com a empresa as regras de insight e os cortes do nível A/B/C.
- Publicar o sistema na nuvem e documentar a configuração (pendente de decisão da equipe sobre o provedor).
