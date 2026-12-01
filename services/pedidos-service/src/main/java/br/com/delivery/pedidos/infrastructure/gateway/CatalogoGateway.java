package br.com.delivery.pedidos.infrastructure.gateway;

import br.com.delivery.pedidos.domain.ProdutoCatalogo;

public interface CatalogoGateway {
    ProdutoCatalogo buscarProduto(Long produtoId);
}
