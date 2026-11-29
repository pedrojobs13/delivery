package br.com.delivery.pedidos.infrastructure.gateway.dto;

import br.com.delivery.pedidos.domain.ItemPedido;
import br.com.delivery.pedidos.domain.Pedido;
import br.com.delivery.pedidos.domain.StatusPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Corpo do PUT /pedidos/internal/{id} no catalogo-service.
 * Os nomes dos campos seguem o PedidoConsultaDto do receptor (L4).
 * Enums vão como String para este serviço não depender dos enums do outro.
 */
public record PedidoCopiaRequest(
        LocalDateTime dataHora,
        Long clienteId,
        String clienteNome,
        String enderecoEntrega,
        String situacao,
        Boolean pago,
        String formaPagamento,
        BigDecimal total,
        List<ItemCopiaRequest> itens
) {

    public record ItemCopiaRequest(
            Long produtoId,
            String produtoNome,
            Integer quantidade,
            BigDecimal precoUnitario,
            BigDecimal subtotal
    ) {
        static ItemCopiaRequest from(ItemPedido item) {
            return new ItemCopiaRequest(
                    item.getProdutoId(),
                    item.getNomeProduto(),
                    item.getQuantidade(),
                    item.getPrecoUnitario(),
                    item.getSubtotal()
            );
        }
    }

    public static PedidoCopiaRequest from(Pedido pedido) {
        List<ItemCopiaRequest> itens = pedido.getItens() == null
                ? List.of()
                : pedido.getItens().stream().map(ItemCopiaRequest::from).toList();

        return new PedidoCopiaRequest(
                pedido.getCriadoEm(),
                null, // o pedidos-service ainda não guarda clienteId
                pedido.getClienteNome(),
                pedido.getEnderecoEntrega(),
                paraSituacao(pedido.getStatus()),
                pedido.getPago(),
                pedido.getFormaPagamento() == null ? null : pedido.getFormaPagamento().name(),
                pedido.getValorTotal(),
                itens
        );
    }

    /**
     * PROVISÓRIO até o grupo unificar os enums.
     * StatusPedido (pedidos) -> SituacaoPedido (consulta). Pela regra do documento,
     * o pagamento mantém o pedido em NOVO; o campo pago=true diferencia.
     */
    static String paraSituacao(StatusPedido status) {
        if (status == null) {
            return null;
        }
        return switch (status) {
            case PENDENTE, CONFIRMADO -> "NOVO";
            case EM_PREPARO -> "EM_PREPARO";
            case SAIU_PARA_ENTREGA -> "EM_ROTA_ENTREGA";
            case ENTREGUE -> "ENTREGUE";
            case CANCELADO -> "CANCELADO";
        };
    }
}
