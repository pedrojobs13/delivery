package br.com.delivery.pedidos.infrastructure.gateway;

import br.com.delivery.pedidos.domain.FormaPagamento;
import br.com.delivery.pedidos.domain.StatusPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoConsultaEnvio(
        LocalDateTime dataHora,
        Long clienteId,
        String clienteNome,
        String enderecoEntrega,
        StatusPedido situacao,
        Boolean pago,
        FormaPagamento formaPagamento,
        BigDecimal total,
        List<ItemConsultaEnvio> itens
) {
}
