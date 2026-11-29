package br.com.delivery.pedidos.infrastructure.gateway.dto;

import java.math.BigDecimal;

/**
 * Um produto no corpo do PUT /catalogo/produtos/internal do catalogo-service.
 * Os nomes dos campos seguem o ProdutoConsulta do receptor (L5).
 * Inclui os indisponíveis: o receptor substitui o catálogo inteiro e filtra na consulta.
 */
public record ProdutoCopiaRequest(
        Long id,
        String nome,
        String descricao,
        BigDecimal precoVenda,
        String imagemUrl,
        Boolean disponivel
) {
}
