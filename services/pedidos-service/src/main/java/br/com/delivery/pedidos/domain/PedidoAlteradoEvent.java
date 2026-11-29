package br.com.delivery.pedidos.domain;

/**
 * Publicado pelo PedidoService sempre que um pedido é criado ou alterado.
 * Carrega só o id: quem trata o evento relê o pedido já confirmado no banco.
 */
public record PedidoAlteradoEvent(Long pedidoId) {
}
