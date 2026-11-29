package br.com.delivery.pedidos.infrastructure.gateway;

import java.math.BigDecimal;

public record ItemConsultaEnvio(
        Long produtoId,
        String produtoNome,
        Integer quantidade,
        BigDecimal precoUnitario,
        BigDecimal subtotal
) {
}
