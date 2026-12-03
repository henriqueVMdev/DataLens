# Computação em Nuvem: publicação do DataLens

## Arquitetura em três camadas

```mermaid
flowchart LR
    U[Navegador] -->|HTTPS| V[Vercel<br/>Front-end Vue]
    U -->|HTTPS + JWT| A[Render<br/>API Java]
    A -->|HTTPS| P[Render<br/>Serviço Python]
    A -->|TLS sslmode=require| B[(Neon ou Azure<br/>PostgreSQL)]
```

| Camada | O que roda | Provedor | Modelo de serviço |
|---|---|---|---|
| Apresentação | Front-end Vue (arquivos estáticos) | Vercel | PaaS (hospedagem com CDN) |
| Aplicação | API Java e serviço Python, cada um no seu container Docker | Render (ou Azure App Service) | PaaS |
| Dados | PostgreSQL | Neon (ou Azure Database for PostgreSQL) | DBaaS, um tipo de PaaS |

O passo a passo da publicação está em [`deploy.md`](deploy.md).

## PaaS, SaaS e IaaS

- **IaaS** (infraestrutura como serviço): o provedor entrega máquinas virtuais, rede e disco; a equipe instala e
  mantém sistema operacional, Java, Python e banco. Exemplo: uma VM no Azure ou na AWS. Não foi usado: daria mais
  trabalho de manutenção sem ganho para o projeto.
- **PaaS** (plataforma como serviço): a equipe entrega o código ou o Dockerfile e o provedor cuida de servidor,
  sistema operacional, rede e HTTPS. É o modelo usado nas três camadas do DataLens.
- **SaaS** (software como serviço): o software pronto, usado pelo navegador. Exemplos no projeto: GitHub (repositório)
  e os próprios painéis da Vercel, do Render e do Neon. Para a empresa parceira, o DataLens publicado também funciona
  como um SaaS: ela usa o sistema pelo navegador sem instalar nada.

Todos os provedores usados são **nuvem pública**: a infraestrutura é compartilhada entre clientes e contratada pela
internet, com isolamento entre contas.

## Pilares aplicados

| Pilar | Como aparece no DataLens |
|---|---|
| Deploy pelo GitHub | Vercel e Render publicam de novo a cada push na branch principal |
| HTTPS | Todos os endereços públicos usam certificado TLS emitido pelo provedor |
| Configuração por variáveis de ambiente | Banco, segredo JWT, URL do Python e CORS vêm de variáveis; o código é o mesmo em todo ambiente |
| Serviços independentes | Front, API e Python sobem, caem e escalam separados; o Python fora do ar não derruba a API (ela responde 503 e registra a falha) |
| CDN | A Vercel distribui os arquivos do front em servidores próximos do usuário |
| Saúde dos serviços | `/saude` (Python) e `/api/saude` (API) são usados pelo Render para saber se o serviço subiu |
| Custo | Só planos gratuitos |

## Segurança

- **Criptografia em trânsito**: HTTPS entre navegador, front e API; TLS entre a API e o banco (`DB_SSLMODE=require`).
- **Segredos fora do repositório**: senha do banco e segredo JWT só existem nos painéis dos provedores. O repositório
  traz apenas os `.env.example`, sem valores, e o `.gitignore` bloqueia qualquer `.env`.
- **CORS**: a API só aceita chamadas do navegador vindas do domínio do front (`CORS_ORIGENS`).
- **Autenticação**: toda rota da API, exceto login e saúde, exige token JWT; senhas guardadas como hash BCrypt.

## Monitoramento

Cada provedor tem o seu painel:

- **Render**: logs de cada serviço em tempo real, histórico de deploys, uso de CPU e memória, e o status do health check.
- **Vercel**: histórico de deploys com o log do build de cada um.
- **Neon**: uso de armazenamento e de tempo de computação, e um editor SQL para conferir os dados gravados.

Além disso, a própria aplicação registra cada envio de planilha na tabela de telemetria, exibida na tela de
Qualidade dos Dados.

## Custo e limitações do plano gratuito

| Provedor | Limite relevante |
|---|---|
| Render (free) | Serviço dorme após 15 minutos sem acesso e leva cerca de um minuto para voltar; 512 MB de memória por serviço |
| Vercel (Hobby) | Uso não comercial; suficiente para um front estático |
| Neon (free) | Armazenamento e horas de computação limitados por mês; o banco também pausa sem uso e volta em segundos |

Custo total: zero. Para uso real pela empresa, o primeiro ajuste seria um plano pago no Render, para a API não dormir.
