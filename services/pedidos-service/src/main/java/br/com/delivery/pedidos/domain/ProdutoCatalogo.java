package br.com.delivery.pedidos.domain;

import lombok.Builder;
import java.math.BigDecimal;

@Builder(toBuilder = true)
public record ProdutoCatalogo(
        Long id,
        String nome,
        BigDecimal precoVenda
) {
}
