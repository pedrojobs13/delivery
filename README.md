# Delivery - Microserviços

Projeto acadêmico de delivery feito com Java 21, Spring Boot e Maven.

## Serviços

- **Catálogo e Consultas** - porta 8081: produtos e consultas de pedidos.
- **Pedidos** - porta 8082: criação, pagamento simulado, situação e cancelamento.
- **Gateway** - porta 8080: encaminha as requisições para os serviços.

Catálogo e Pedidos usam bancos SQLite separados. Pedidos consulta o Catálogo por HTTP.

## Executar o projeto

É necessário ter Java 21 e Maven instalados. Na raiz do projeto, confira as versões:

```powershell
java -version
mvn -version
```

O Maven deve indicar Java 21. Abra três terminais na raiz do projeto e execute um comando em cada terminal:

```powershell
mvn -pl services/catalogo-service spring-boot:run
```

```powershell
mvn -pl services/pedidos-service spring-boot:run
```

```powershell
mvn -pl services/api-gateway spring-boot:run
```

Aguarde cada serviço iniciar antes de fazer as requisições. Os arquivos `catalogo.db` e `pedido.db` são criados nas pastas dos respectivos serviços.

## Testar no Postman

Importe a coleção `postman/Delivery - Testes dos microserviços.postman_collection.json` pelo botão **Import**. A coleção contém requisições e verificações para os serviços. Confira suas variáveis e dados de produto antes de executar: a carga inicial mencionada nela deve ser confirmada no ambiente usado.

Para testar manualmente pelo Gateway:

1. Use `GET http://localhost:8080/catalogo/produtos` para consultar os produtos.
2. Escolha um produto disponível e anote seu ID e preço.
3. Envie `POST http://localhost:8080/pedidos` com os dados do cliente e do item. O preço informado deve ser igual ao preço do Catálogo.

```json
{
  "clienteNome": "Cliente Teste",
  "enderecoEntrega": "Rua Teste, 100",
  "itens": [
    {
      "produtoId": 1,
      "quantidade": 1,
      "precoUnitario": 10.00
    }
  ]
}
```

Substitua `produtoId` e `precoUnitario` pelos valores de um produto existente. Guarde o ID retornado para os próximos testes.

## Rotas principais

Os endereços abaixo usam o Gateway em `http://localhost:8080`:

| Método | Caminho | Ação |
| --- | --- | --- |
| GET | `/catalogo/produtos` | Lista produtos disponíveis. |
| GET | `/catalogo/produtos/{id}` | Busca um produto disponível. |
| POST | `/pedidos` | Cria um pedido. |
| GET | `/pedidos/{id}` | Busca a cópia do pedido em Consultas. |
| POST | `/pedidos/{id}/pagar` | Simula o pagamento. |
| PATCH | `/pedidos/{id}/situacao` ou `/pedidos/{id}/avancar-situacao` | Avança a situação informada. |
| POST | `/pedidos/{id}/sincronizar` | Reenvia manualmente a cópia para Consultas. |
| PATCH | `/pedidos/{id}/cancelar` | Cancela o pedido quando permitido. |
| GET | `/pedidos/contagens` | Consulta a contagem por situação no Catálogo. |

Para pagar, use `{"formaPagamento":"PIX"}`. Para avançar, use, por exemplo, `{"situacao":"EM_PREPARO"}` após o pagamento. O cancelamento não faz estorno real.

O Gateway encaminha `GET /pedidos` e `GET /pedidos/{id}` para Consultas. A listagem aceita os filtros opcionais `status` e `pago`. Pedidos ainda mantém suas rotas de consulta direta na porta 8082.

## Observações

- Depois de salvar um pedido, o serviço de Pedidos tenta atualizar a cópia em Consultas. Se o envio falhar, o pedido permanece salvo e a falha aparece no log. É possível reenviar com `POST /pedidos/{id}/sincronizar` pelo Gateway; não há fila ou reenvio automático.
- Bancos SQLite antigos podem manter restrições antigas de situações e pagamentos; defina uma atualização que preserve os dados antes de usá-los com os novos valores.
- Os nomes de situação foram mantidos para compatibilidade e precisam ser alinhados com o grupo.
- A rota interna `PUT /catalogo/produtos/internal`, acessada diretamente na porta 8081, substitui a lista de produtos do banco. Use somente com dados de teste preparados para isso.
- A rota antiga `/pedidos/pre-validacoes` não está no controller atual.
