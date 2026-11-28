package br.com.delivery.pedidos.api.dto;

public record ProdutoCatalogoResponse(
        Long id,
        String nome,
        boolean disponivel
) {
}
