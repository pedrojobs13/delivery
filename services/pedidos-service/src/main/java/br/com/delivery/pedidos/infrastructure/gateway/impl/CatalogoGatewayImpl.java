package br.com.delivery.pedidos.infrastructure.gateway.impl;

import br.com.delivery.pedidos.domain.CatalogoGateway;
import br.com.delivery.pedidos.domain.ProdutoCatalogo;
import br.com.delivery.pedidos.infrastructure.gateway.CatalogoFeignClient;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import lombok.extern.slf4j.Slf4j;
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
            return ProdutoCatalogo.builder()
                    .id(response.id())
                    .nome(response.nome())
                    .disponivel(response.disponivel())
                    .build();
        } catch (FeignException.NotFound e) {
            throw new NoSuchElementException(
                    "Produto não encontrado no catálogo: " + produtoId
            );
        }
    }
}
