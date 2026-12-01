package br.com.delivery.pedidos.infrastructure.gateway.impl;

import br.com.delivery.pedidos.infrastructure.gateway.CatalogoGateway;
import br.com.delivery.pedidos.domain.ProdutoCatalogo;
import br.com.delivery.pedidos.infrastructure.gateway.feign.CatalogoFeignClient;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.NoSuchElementException;

@RequiredArgsConstructor
@Component
public class CatalogoGatewayImpl implements CatalogoGateway {
    private final CatalogoFeignClient feignClient;

    @Override
    public ProdutoCatalogo buscarProduto(Long produtoId) {
        try {
            var response = feignClient.buscarProduto(produtoId);
            if (response == null || !produtoId.equals(response.id()) || response.precoVenda() == null) {
                throw new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE,
                        "Resposta incompleta do catálogo para o produto " + produtoId
                );
            }
            return ProdutoCatalogo.builder()
                    .id(response.id())
                    .nome(response.nome())
                    .precoVenda(response.precoVenda())
                    .build();
        } catch (FeignException.NotFound e) {
            throw new NoSuchElementException(
                    "Produto não encontrado no catálogo: " + produtoId
            );
        }
    }
}
