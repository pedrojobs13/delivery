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

Cada serviço tem seu próprio banco SQLite. Pedidos consulta o Catálogo por HTTP.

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

Para usar o Gateway, abra mais um terminal:

```bash
mvn -pl services/api-gateway spring-boot:run
```

Os bancos ficam nas pastas de cada serviço.

## Endpoints

### 1. Catálogo (`http://localhost:8081`)

* `GET /catalogo/produtos/{id}`: Consulta dados de um produto no catálogo.

### 2. Pedidos (`http://localhost:8082`)

* `POST /pedidos`: cria um pedido.
* `POST /pedidos/{id}/pagar`: simula o pagamento.
* `PATCH /pedidos/{id}/avancar-situacao`: avança a situação do pedido.
* `PATCH /pedidos/{id}/cancelar`: cancela o pedido.
* `POST /pedidos/{id}/sincronizar`: reenvia o pedido para Consultas pela porta 8082.

### 3. Consultas de pedidos

Use `GET /pedidos` para listar os pedidos e `GET /pedidos/{id}` para buscar um pedido. Essas rotas são atendidas pelo Catálogo, na porta 8081, ou pelo Gateway, na porta 8080. Os filtros de situação e pagamento ainda não estão disponíveis.

Depois de criar ou alterar um pedido, o serviço de Pedidos tenta atualizar a cópia usada na consulta. Se o envio falhar, o pedido continua salvo e a falha aparece no log. Nesse caso, é preciso reenviar manualmente; não há reenvio automático.

**Pontos para revisão:** bancos SQLite antigos podem precisar de atualização para aceitar as novas situações e formas de pagamento. O `clienteId` é enviado como `null`, pois ainda não existe no modelo de Pedidos. O grupo também precisa revisar o campo de disponibilidade do produto.

A coleção em `postman/` ainda precisa ser atualizada.
