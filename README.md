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

* `POST /pedidos`: Cria um novo pedido com status inicial `PENDENTE` e `pago = false`.
* `POST /pedidos/{id}/pagar`: Simula o pagamento do pedido (ex: `PIX`, `CARTAO_CREDITO`, `CARTAO_DEBITO`, `DINHEIRO`). Avança o status do pedido de `PENDENTE` para `CONFIRMADO` e define `pago = true` com timestamp `pagoEm`.
* `PATCH /pedidos/{id}/avancar-situacao`: Avança para a próxima situação permitida, informada no JSON. Exemplo: `{"situacao":"EM_PREPARO"}`.
* `PATCH /pedidos/{id}/cancelar`: Cancela um pedido em situação permitida.
* `POST /pedidos/{id}/sincronizar`: Reenvia manualmente o pedido ao serviço de Consultas, diretamente na porta 8082.

### 3. Consultas de pedidos

As consultas `GET /pedidos` e `GET /pedidos/{id}` são atendidas pelo serviço de consultas no Catálogo (`http://localhost:8081`). Pelo Gateway (`http://localhost:8080`), os mesmos caminhos são direcionados para esse serviço. Os filtros de status e pagamento antes disponíveis no serviço de Pedidos não estão implementados nessas consultas.

Após criar, pagar, avançar ou cancelar um pedido, Pedidos tenta enviar a cópia a Consultas. Se a comunicação falhar, o pedido continua salvo, a falha aparece no log e é preciso reenviar manualmente. Não há fila nem reenvio automático; falhas e alterações próximas podem deixar a consulta desatualizada.

**Limitações atuais:** bancos SQLite criados anteriormente podem manter restrições antigas de situações e pagamentos e precisam de atualização que preserve os dados. O identificador do cliente é enviado como `null`, pois não existe no modelo atual de Pedidos. O contrato de disponibilidade do produto foi ajustado e deve ser revisado com o grupo.

A coleção `postman/delivery-microservices.postman_collection.json` ainda precisa ser atualizada para refletir as rotas atuais.
