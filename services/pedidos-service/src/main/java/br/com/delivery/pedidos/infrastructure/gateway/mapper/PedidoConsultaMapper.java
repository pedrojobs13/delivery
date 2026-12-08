package br.com.delivery.pedidos.infrastructure.gateway.mapper;

import br.com.delivery.pedidos.api.dto.ItemConsultaEnvio;
import br.com.delivery.pedidos.api.dto.ItemPedidoResponse;
import br.com.delivery.pedidos.api.dto.PedidoConsultaEnvio;
import br.com.delivery.pedidos.api.dto.PedidoResponse;
import br.com.delivery.pedidos.domain.StatusPedido;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Component
public final class PedidoConsultaMapper {

    public static PedidoConsultaEnvio paraEnvio(PedidoResponse pedido) {
        List<ItemConsultaEnvio> itens = new ArrayList<>();

        for (ItemPedidoResponse item : pedido.itens()) {
            itens.add(new ItemConsultaEnvio(
                    item.produtoId(),
                    item.nomeProduto(),
                    item.quantidade(),
                    item.precoUnitario().doubleValue(),
                    item.subtotal().doubleValue()
            ));
        }

        String formaPagamento = null;
        if (pedido.formaPagamento() != null) {
            formaPagamento = pedido.formaPagamento().name();
        }

        return new PedidoConsultaEnvio(
                pedido.criadoEm(),
                null, // PedidoResponse ainda não tem clienteId
                pedido.clienteNome(),
                pedido.enderecoEntrega(),
                converterSituacao(pedido.status()),
                pedido.pago(),
                formaPagamento,
                pedido.valorTotal().doubleValue(),
                itens
        );
    }

    private static String converterSituacao(StatusPedido status) {
        return switch (status) {
            case PENDENTE -> "NOVO";
            case CONFIRMADO -> "CONFIRMADO";
            case SAIU_PARA_ENTREGA -> "EM_ROTA_ENTREGA";
            case EM_PREPARO, ENTREGUE, CANCELADO -> status.name();
        };
    }
}