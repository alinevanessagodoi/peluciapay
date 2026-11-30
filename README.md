# PelúciaPay

Aplicação Full Stack desenvolvida para um desafio técnico de Desenvolvedor Júnior, com foco na integração de pagamentos para reservas de eventos.

## Objetivo

Criar, consultar e acompanhar pagamentos em ambiente de testes, sem movimentação de dinheiro real.

## Funcionalidades

- Formulário responsivo de reserva com nome e e-mail.
- Valor demonstrativo de R$ 100,00 definido pelo back-end.
- Criação e persistência de pagamentos no MySQL.
- Integração com Stripe Checkout em sandbox.
- Consulta do status financeiro e atualização do registro local.
- Páginas de confirmação e interrupção do pagamento.
- Validação de dados, mensagens de erro e feedback visual.

## Tecnologias

Java 21, Spring Boot 3.5.7, Spring Data JPA, Hibernate, Bean Validation, MySQL, Maven, Stripe API, HTML5, CSS3 e JavaScript (Fetch API). Desenvolvimento no IntelliJ IDEA, com testes manuais utilizando Windows PowerShell 5.1, MySQL e Chrome DevTools.

## Arquitetura

| Camada | Responsabilidade |
|---|---|
| Controller | Receber requisições HTTP |
| Service | Regras de negócio e integração externa |
| Repository | Consulta e persistência dos dados |
| Model | Representação das entidades |
| DTO | Entrada validada e transferência de dados |
| Exception | Tratamento centralizado de exceções |
| resources/static | Interface web |

## Pré-requisitos

- JDK 21.
- Maven 3.9.x (utilizado 3.9.9, integrado ao IntelliJ IDEA).
- MySQL 8.
- Conta Stripe com acesso ao ambiente de testes e chave secreta de teste própria.

## Configuração do banco de dados

Execute os comandos abaixo no MySQL com uma conta administrativa. Substitua a senha de exemplo por uma senha própria. Se o usuário já existir, utilize suas credenciais existentes ou configure outro usuário.

```sql
CREATE DATABASE IF NOT EXISTS peluciapay
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'peluciapay_user'@'localhost' IDENTIFIED BY 'SUBSTITUA_POR_SUA_SENHA';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
  ON peluciapay.* TO 'peluciapay_user'@'localhost';
```

O Hibernate cria ou atualiza a tabela `pagamentos` na inicialização (`ddl-auto=update`, configuração de desenvolvimento).

## Variáveis de ambiente

O arquivo `.env.example` apresenta um modelo sem credenciais reais. O Spring Boot não carrega esse arquivo automaticamente.

| Variável | Finalidade | Padrão |
|---|---|---|
| SERVER_PORT | Porta HTTP | 8081 |
| APP_BASE_URL | URL de retorno do Checkout | http://localhost:8081 |
| DB_URL | URL JDBC | jdbc:mysql://localhost:3306/peluciapay |
| DB_USERNAME | Usuário MySQL | peluciapay_user |
| DB_PASSWORD | Senha MySQL | Obrigatória |
| STRIPE_SECRET_KEY | Chave secreta Stripe de teste (`sk_test_`) | Obrigatória |

Se alterar a porta, ajuste também APP_BASE_URL. Nunca utilize credenciais de produção ou publique senhas.

## Como executar

Clone este repositório utilizando a URL disponível no botão Code do GitHub e abra o terminal na pasta que contém o `pom.xml`.

### IntelliJ IDEA

1. Abra o projeto Maven e selecione o JDK 21.
2. Em Run > Edit Configurations, configure uma execução Application para `com.peluciapay.PeluciaPayApplication`.
3. Adicione DB_PASSWORD e STRIPE_SECRET_KEY nas variáveis de ambiente da configuração local. Configure as demais variáveis se necessário.
4. Execute a aplicação.

### Windows PowerShell 5.1

Com Java 21 e Maven instalados e disponíveis no PATH, execute:

```powershell
$env:DB_PASSWORD = Read-Host 'Senha do MySQL'
$env:STRIPE_SECRET_KEY = Read-Host 'Chave Stripe de teste'
mvn spring-boot:run
```

Read-Host evita inserir os valores diretamente no histórico de comandos, mas a digitação fica visível no terminal. Utilize um ambiente privado. As variáveis ficam disponíveis na sessão atual.

Para gerar o executável:

```powershell
mvn clean package
java -jar target/peluciapay-0.0.1-SNAPSHOT.jar
```

Também é possível executar clean e package pelo painel Maven do IntelliJ. Mantenha as variáveis de ambiente configuradas ao iniciar o JAR.

Acesse http://localhost:8081.

## API REST

| Método | Endpoint | Finalidade |
|---|---|---|
| POST | /api/pagamentos | Criar pagamento e sessão Checkout (HTTP 201) |
| GET | /api/pagamentos/sessao/{idSessao} | Consultar a Stripe e atualizar o status local |

Exemplo de entrada POST:

```json
{"nomeCliente":"Cliente Teste","emailCliente":"cliente@example.com"}
```

A resposta de criação inclui id, descrição, valor, status e URL de pagamento. Dados inválidos retornam HTTP 400; pagamentos não encontrados retornam HTTP 404. Falhas de integração recebem tratamento de erro, sem retornar credenciais ao cliente.

## Integração com a Stripe

1. O formulário envia os dados à API local.
2. O back-end valida os dados e registra o pagamento como PENDENTE.
3. StripeService utiliza RestClient e autenticação Bearer para criar uma sessão Checkout, convertendo o valor para centavos e associando a referência local.
4. O identificador da sessão é persistido no MySQL e a URL do Checkout é retornada ao navegador.
5. O cliente realiza o pagamento simulado na página hospedada pela Stripe.
6. No retorno de sucesso, o front-end consulta a API local, que verifica a sessão diretamente na Stripe, conferindo identificador, valor, moeda, referência e ambiente de testes.
7. O status é atualizado no banco e apresentado na interface.

Status locais: PENDENTE, APROVADO, EXPIRADO e ERRO_INTEGRACAO. A interrupção do Checkout não significa cancelamento financeiro. Uma recusa pode manter a sessão pendente para nova tentativa.

## Como simular pagamentos

Use exclusivamente o Checkout em ambiente de testes, com dados fictícios. Para aprovação, utilize o cartão de teste Stripe `4242 4242 4242 4242`; para saldo insuficiente, `4000 0000 0000 9995`. Informe validade futura e CVC fictício válido. Não utilize cartões reais.

## Segurança

- Credenciais externas ao código-fonte, por variáveis de ambiente.
- Restrição a chaves secretas de teste.
- Arquivo `.env.example` sem credenciais reais e `.gitignore` para arquivos locais sensíveis.
- Usuário MySQL dedicado com privilégios limitados ao banco da aplicação.
- Valor definido pelo servidor, utilizando BigDecimal.
- Validação de nome e e-mail no back-end.
- Conferência dos dados da transação diretamente com o gateway.
- Checkout hospedado pela Stripe, sem coleta de dados de cartão pela aplicação.
- Chave de idempotência na criação da sessão Stripe, baseada no identificador local.
- Tratamento centralizado de erros e ocultação de detalhes internos nas respostas padrão.

## Testes realizados

Validação manual em 28 e 29/11/2026, com PowerShell, MySQL, navegador e Stripe Sandbox.

| Teste | Resultado observado |
|---|---|
| Inicialização Spring Boot, conexão MySQL e criação da tabela | Sucesso |
| Comunicação autenticada com Stripe Sandbox | Sucesso |
| POST válido e persistência de pagamento | Sucesso |
| Nome vazio e e-mail inválido | HTTP 400 |
| Falha inicial de integração e persistência de ERRO_INTEGRACAO | Sucesso |
| Correção de incompatibilidade da API Stripe | Sucesso |
| Criação de sessão, URL e persistência do identificador | Sucesso |
| Associação entre pagamento local e sessão Stripe | Sucesso |
| Consulta de pagamento pendente | PENDENTE |
| Pagamento simulado aprovado e confirmação pela API | APROVADO |
| Atualização de pagamento aprovado no MySQL | Sucesso |
| Cartão com saldo insuficiente e mensagem de recusa | Recusa exibida |
| Consulta após recusa | PENDENTE |
| Tratamento global de validação com mensagens por campo | HTTP 400 |
| Consulta de pagamento inexistente com mensagem personalizada | HTTP 404 |
| Carregamento do front-end e responsividade a 685px | Sucesso |
| Formulário integrado à API e redirecionamento ao Checkout | Sucesso |
| Aprovação pelo navegador e retorno à página de sucesso | Sucesso |
| Consulta automática, exibição do valor e status aprovado | Sucesso |
| Retorno à página de interrupção e à página inicial | Sucesso |
| Criação de sessão após externalização das URLs | Sucesso |
| Empacotamento Maven pelo IntelliJ | JAR gerado com sucesso |

Nenhuma movimentação de dinheiro real foi realizada. A validação funcional foi manual; a geração do JAR não comprova cobertura de testes automatizados.

## Problemas encontrados e soluções

### Incompatibilidade com a API Stripe (28/11/2026)

A criação da sessão retornou HTTP 500 na aplicação, decorrente de HTTP 400 da Stripe. A investigação envolveu reprodução via PowerShell, consulta ao MySQL e análise dos logs do IntelliJ.

O código inicialmente sugerido pela IA utilizava `payment_method_types`, incompatível com a versão da API utilizada. O parâmetro foi substituído por `allowed_payment_method_types`, conforme orientação retornada pela Stripe. Uma nova requisição POST confirmou a criação da sessão e o retorno da URL com status PENDENTE.

### Carregamento do JavaScript

Durante os testes do formulário, foram utilizados Chrome DevTools, inspeção do script e reinicialização da aplicação para investigar o envio incorreto. Após recarregar a página, o envio assíncrono e o redirecionamento funcionaram. A causa exata não foi confirmada.

## Uso de Inteligência Artificial

Ferramenta: ChatGPT (OpenAI). Utilizada para planejamento, aprendizado, geração assistida de código, diagnóstico e revisão durante o desenvolvimento.

| Etapa | Apoio específico da IA | Revisão e validação |
|---|---|---|
| Arquitetura e configuração | Maven, Spring Boot, MySQL, variáveis de ambiente | Inicialização local, conexão e inspeção da tabela com SHOW TABLES e DESCRIBE |
| Back-end | Entidade Pagamento, repository, DTOs, controllers, services, validações e exceções | Revisão dos conceitos e testes POST/GET, HTTP 400/404 e persistência |
| Gateway | RestClient, autenticação, centavos, idempotência, criação e consulta de sessões, verificações de integridade | Análise de logs, correção do parâmetro incompatível, testes de aprovação e recusa e consulta ao banco |
| Front-end | HTML semântico, acessibilidade básica, CSS Grid/Flexbox/media queries, Fetch API, async/await, feedback, bloqueio de botão e páginas de resultado | Chrome DevTools, teste responsivo, envio do formulário, aprovação e interrupção pelo navegador |
| Segurança e entrega | .gitignore, .env.example, URLs configuráveis, organização do README e Maven | Conferência dos arquivos Git, busca por padrões de chaves Stripe, teste de redirecionamento e empacotamento |

A desenvolvedora implementou e revisou progressivamente os trechos assistidos, estudando suas responsabilidades e executando testes locais. Sugestões da IA foram ajustadas conforme os resultados observados, como demonstrado no caso da incompatibilidade da API Stripe. A documentação também foi organizada com apoio da ferramenta.

## Limitações e melhorias futuras

- MVP demonstrativo com valor fixo e sem movimentação real.
- Sem webhooks: o status é sincronizado mediante consulta, não por notificações automáticas do gateway.
- Sem autenticação de usuários; a consulta utiliza o identificador da sessão. Não compartilhar URLs de sessões.
- A chave de idempotência atual depende do ID local; reinicializações do banco usando a mesma conta Stripe podem causar colisões. Não há garantia de deduplicação de reservas distintas.
- Validação predominantemente manual; ampliar testes automatizados e tratamento de falhas.
- Configuração de desenvolvimento do banco; para produção, seriam necessárias migrações, controles de acesso, monitoramento e revisão de segurança.
- Execução local; sem endereço público de hospedagem informado.

## Status

MVP funcional em ambiente de testes, desenvolvido para avaliação técnica. Não destinado a pagamentos reais ou uso em produção.
