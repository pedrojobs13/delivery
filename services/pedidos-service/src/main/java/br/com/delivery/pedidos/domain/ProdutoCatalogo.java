package br.com.delivery.pedidos.domain;

import lombok.Builder;

@Builder(toBuilder = true)
public record ProdutoCatalogo(
        Long id,
        String nome,
        boolean disponivel
) {
}
