# Delivery — Microserviços

Base inicial do trabalho da disciplina, desenvolvida com **Java 21**, **Spring Boot** e **Maven**.

## Estrutura

```text
services/
  catalogo-service/  # Porta 8081 (SQLite encapsulado em services/catalogo-service/catalogo.db)
  pedidos-service/   # Porta 8082 (SQLite encapsulado em services/pedidos-service/pedido.db)
postman/
  delivery-microservices.postman_collection.json
```

Os serviços operam de forma desacoplada seguindo o padrão *Database per Service*. O `pedidos-service` consulta o `catalogo-service` via HTTP (`CatalogoFeignClient`).

## Pré-requisitos

- JDK 21
- Maven 3.6.3 ou superior

## Executar localmente

Em um terminal, inicie o Catálogo:

```bash
mvn -pl services/catalogo-service spring-boot:run
```

Em outro terminal, inicie Pedidos:

```bash
mvn -pl services/pedidos-service spring-boot:run
```

> **Isolamento de Banco SQLite:** O plugin `spring-boot-maven-plugin` está configurado com `workingDirectory` no diretório de cada módulo. Dessa forma, mesmo iniciando a partir da raiz com `-pl`, o banco de dados SQLite de cada serviço é mantido estritamente encapsulado dentro do seu próprio diretório.

## Endpoints

### 1. Catálogo (`http://localhost:8081`)

* `GET /catalogo/produtos/{id}`: Consulta dados de um produto no catálogo.

### 2. Pedidos (`http://localhost:8082`)

* `POST /pedidos/pre-validacoes`: Pré-valida disponibilidade do item no catálogo.
* `POST /pedidos`: Cria um novo pedido com status inicial `PENDENTE` e `pago = false`.
* `POST /pedidos/{id}/pagar`: Simula o pagamento do pedido (ex: `PIX`, `CARTAO_CREDITO`, `CARTAO_DEBITO`, `DINHEIRO`). Avança o status do pedido de `PENDENTE` para `CONFIRMADO` e define `pago = true` com timestamp `pagoEm`.
* `GET /pedidos/{id}`: Consulta os detalhes do pedido por ID.
* `GET /pedidos`: Lista pedidos com suporte a filtros opcionais por `status` e `pago` (ex: `/pedidos?status=CONFIRMADO&pago=true`).

A coleção completa para testes está disponível em `postman/delivery-microservices.postman_collection.json`.

## Sincronização entre os serviços

Cada serviço tem o seu banco. O `pedidos-service` é o lado de escrita; o `catalogo-service` guarda uma **cópia** de cada pedido e do catálogo para as consultas. Um serviço nunca acessa o banco do outro.

### Como a cópia chega

1. Criar, pagar, mudar a situação ou cancelar um pedido publica o evento `PedidoAlteradoEvent`.
2. Depois do **commit**, o `SincronizacaoPedidoListener` relê o pedido e envia `PUT /pedidos/internal/{id}` ao `catalogo-service` (Feign, `DadosConsultaFeignClient`). O envio roda em outra thread (`@Async`): a resposta ao cliente não espera o outro serviço.
3. Se o `catalogo-service` estiver fora do ar, o pedido **continua salvo** e a falha vai para o log. A cópia é reenviada com:

```bash
curl -i -X POST localhost:8082/pedidos/{id}/sincronizar
```

| Resposta | Significado |
|---|---|
| `204` | Cópia enviada |
| `404` | Pedido não existe |
| `503` | Serviço de consulta indisponível; tente de novo depois |

### Endereços

| Serviço | Local | Variável |
|---|---|---|
| API Gateway (entrada pública) | `http://localhost:8080` | — |
| catalogo-service (consulta) | `http://localhost:8081` | `CATALOGO_SERVICE_BASE_URL` (usada pelo pedidos-service) |
| pedidos-service (escrita) | `http://localhost:8082` | — |

As rotas `/internal` só existem entre os serviços: a gateway não as publica e responde `404`.

O client da sincronização tem timeout de 2 s para conectar e 3 s para ler (`spring.cloud.openfeign.client.config.dadosConsulta.*`).

### Testar

Coleção: `postman/l6-sincronizacao.postman_collection.json`. A pasta **Sincronização** cobre o fluxo normal; a pasta **Falha e reenvio** mostra o pedido salvo com o `catalogo-service` parado e o reenvio depois que ele volta.

Testes unitários:

```bash
mvn -pl services/pedidos-service test
```
