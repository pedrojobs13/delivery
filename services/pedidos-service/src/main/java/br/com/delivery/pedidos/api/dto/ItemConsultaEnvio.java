package br.com.delivery.pedidos.api.dto;

public record ItemConsultaEnvio(
        Long produtoId,
        String produtoNome,
        Integer quantidade,
        Double precoUnitario,
        Double subtotal
) {
}
