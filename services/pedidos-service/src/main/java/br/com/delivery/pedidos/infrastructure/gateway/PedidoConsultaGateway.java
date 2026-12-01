package br.com.delivery.pedidos.infrastructure.gateway;

import br.com.delivery.pedidos.api.dto.PedidoResponse;

public interface PedidoConsultaGateway {
    void atualizar(PedidoResponse pedido);
}
