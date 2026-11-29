package br.com.delivery.pedidos.infrastructure.gateway;

import br.com.delivery.pedidos.api.dto.ItemPedidoResponse;
import br.com.delivery.pedidos.api.dto.PedidoResponse;

import java.util.ArrayList;
import java.util.List;

public class PedidoConsultaConversor {

    public static PedidoConsultaEnvio converter(PedidoResponse pedido) {
        List<ItemConsultaEnvio> itens = new ArrayList<>();

        for (ItemPedidoResponse item : pedido.itens()) {
            itens.add(new ItemConsultaEnvio(
                    item.produtoId(),
                    item.nomeProduto(),
                    item.quantidade(),
                    item.precoUnitario(),
                    item.subtotal()
            ));
        }

        return new PedidoConsultaEnvio(
                pedido.criadoEm(),
                null,
                pedido.clienteNome(),
                pedido.enderecoEntrega(),
                pedido.status(),
                pedido.pago(),
                pedido.formaPagamento(),
                pedido.valorTotal(),
                itens
        );
    }
}
