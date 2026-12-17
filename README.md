# Compensa

Simulador de compensação financeira entre cooperativas de crédito, feito com **Java**, **Spring Boot**, **RabbitMQ** e **Angular**.

Quando várias cooperativas transferem dinheiro entre si, não faz sentido pagar uma transferência por vez. A compensação soma tudo que cada uma deve e tem a receber, e no fim cada cooperativa acerta só a diferença.

Exemplo: se a Cerrado manda R$ 100 pra Ipê e a Ipê manda R$ 30 pra Cerrado, só R$ 70 precisam mudar de mão.

![Tela do painel com as transferências e os saldos do último ciclo](docs/tela.png)

As cooperativas e os valores são inventados. É um projeto de estudo, não segue as regras oficiais de compensação do Banco Central.

## Como funciona

```mermaid
flowchart LR
    painel[painel<br>Angular] --> api[transferencias-api]
    painel --> comp[compensacao-service]
    api -- transferencia.criada --> rabbit((RabbitMQ))
    rabbit --> comp
    comp -- ciclo.fechado --> rabbit
    rabbit --> api
```

1. A `transferencias-api` salva a transferência como pendente e publica um evento.
2. O `compensacao-service` recebe o evento e guarda como lançamento em aberto.
3. Ao fechar o ciclo, ele calcula o saldo de cada cooperativa e avisa que terminou.
4. A `transferencias-api` recebe o aviso e marca as transferências como compensadas.

Cada serviço tem seu próprio banco, eles só conversam pelo RabbitMQ.

## Como rodar

Precisa só do Docker:

```bash
docker compose up --build
```

| O que | Endereço |
|---|---|
| Painel | http://localhost:4200 |
| RabbitMQ (usuário e senha `compensa`) | http://localhost:15672 |

Para rodar os testes (Java 17, Maven e Docker ligado):

```bash
cd transferencias-api   # ou compensacao-service
mvn verify
```

## O que tem em cada pasta

| Pasta | O que faz |
|---|---|
| `transferencias-api` | Cadastra e lista as transferências |
| `compensacao-service` | Junta as transferências, calcula os saldos e fecha o ciclo |
| `painel` | Tela em Angular que usa os dois serviços |
| `docker` | Script que cria os dois bancos |
| `.github/workflows` | Roda os testes a cada push |

### transferencias-api

| Classe | O que faz |
|---|---|
| `TransferenciaController` | Recebe as chamadas da tela e valida os campos |
| `TransferenciaService` | Confere se as cooperativas existem e salva a transferência junto com o evento |
| `EventoSaidaService` | Grava no banco o evento que vai ser enviado |
| `PublicadorDeEventos` | A cada 2 segundos manda os eventos pendentes pro RabbitMQ |
| `CicloFechadoListener` | Recebe o aviso do ciclo e marca as transferências como compensadas |
| `TratadorDeErros` | Transforma os erros em uma resposta que a tela consegue mostrar |

### compensacao-service

| Classe | O que faz |
|---|---|
| `TransferenciaCriadaListener` | Recebe as transferências que chegam pela fila |
| `LancamentoService` | Guarda o lançamento e ignora se ele já tinha chegado |
| `CicloService` | Pega o que está em aberto, pede o cálculo e fecha o ciclo |
| `CalculadoraDeSaldos` | Soma o que cada cooperativa paga e recebe |
| `AvisoDeCicloFechado` | Avisa a outra API que o ciclo fechou |

### painel

| Parte | O que faz |
|---|---|
| `nova-transferencia` | Formulário de cadastro |
| `lista-transferencias` | Tabela com a situação de cada transferência |
| `saldos-ciclo` | Botão de fechar o ciclo e o saldo de cada cooperativa |
| `compensa-api.ts` | Todas as chamadas HTTP ficam aqui |

## Por que fiz assim

**Por que dois serviços?**
Cadastrar transferência e calcular compensação são coisas diferentes. Separando, dá pra continuar cadastrando mesmo se a compensação estiver fora do ar. Num sistema desse tamanho um serviço só resolveria, mas eu queria praticar a comunicação entre eles.

**Por que RabbitMQ e não uma chamada HTTP?**
Com HTTP, se a compensação estivesse fora do ar a transferência daria erro ou se perderia. Com a fila, a mensagem espera o serviço voltar. Não usei Kafka porque aqui não preciso guardar o histórico das mensagens, só entregar, tentar de novo e separar as que deram erro.

**Por que salvar o evento no banco antes de enviar?**
Se eu salvasse a transferência e o RabbitMQ caísse antes do envio, ela nunca seria compensada. Por isso a transferência e o evento são gravados na mesma transação, e o envio acontece depois. Esse padrão se chama *outbox*.

**E se a mesma mensagem chegar duas vezes?**
Pode acontecer, e somar duas vezes daria saldo errado. O lançamento usa o mesmo id da transferência, então o segundo é ignorado.

**E se a mensagem vier com erro?**
Depois de 3 tentativas ela vai pra uma fila separada, a DLQ. Assim não trava as outras e dá pra ver o que aconteceu.

**E se fecharem o ciclo duas vezes ao mesmo tempo?**
A busca trava as linhas no banco (`PESSIMISTIC_WRITE`). O segundo fechamento espera o primeiro terminar e não soma os mesmos lançamentos.

**Por que `BigDecimal`?**
Com `double` os centavos não batem: `0.1 + 0.2` dá `0.30000000000000004`.

**Por que Docker?**
Pra rodar tudo com um comando, sem precisar instalar Java, Node, PostgreSQL e RabbitMQ na máquina.

**Por que as senhas estão no `docker-compose.yml`?**
São só pra rodar no próprio computador, e as portas do PostgreSQL e do RabbitMQ só abrem pro `localhost`. Os serviços leem a senha de variável de ambiente (`DB_PASSWORD` e `RABBIT_PASSWORD`), então em produção ela viria do servidor, não do código.

**Por que o painel busca os dados a cada 3 segundos?**
A situação muda depois, quando a mensagem volta pela fila. Buscar de tempo em tempo foi o jeito mais simples de mostrar isso. Com muitos usuários, WebSocket seria melhor.

## Vendo a fila funcionar

### Se a compensação cair

1. Com tudo rodando, pare o serviço: `docker compose stop compensacao-service`
2. Cadastre umas transferências. O painel avisa que a compensação está fora, mas o cadastro continua funcionando.

![Painel avisando que a compensação está fora do ar, com três transferências pendentes](docs/compensacao-fora.png)

As mensagens ficam esperando na fila. Aqui são 3 na coluna *Ready*:

![Fila compensacao.transferencia-criada com 3 mensagens esperando](docs/filas.png)

3. Ligue de novo: `docker compose start compensacao-service`. Ele lê o que estava na fila e as transferências aparecem no painel como "esperando compensação".

As filas que terminam em `.dlq` guardam as mensagens que deram erro.

### Se o RabbitMQ cair

1. Pare o RabbitMQ: `docker compose stop rabbitmq`
2. Cadastre uma transferência. Ela é salva normalmente e o evento fica guardado no banco.
3. Ligue de novo: `docker compose start rabbitmq`
4. Depois de alguns segundos o evento é enviado e ela entra na contagem.

## O que falta

- Login e permissões
- Fechar o ciclo em horário programado
- Tela pra ver e reprocessar o que caiu na DLQ

## Stack

Java 17 · Spring Boot · Spring Data JPA · RabbitMQ · PostgreSQL · Flyway · JUnit · Mockito · Testcontainers · Angular · Docker
