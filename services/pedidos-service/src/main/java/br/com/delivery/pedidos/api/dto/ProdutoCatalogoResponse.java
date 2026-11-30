package br.com.delivery.pedidos.api.dto;

import java.math.BigDecimal;

public record ProdutoCatalogoResponse(
        Long id,
        String nome,
        BigDecimal precoVenda
) {
}
