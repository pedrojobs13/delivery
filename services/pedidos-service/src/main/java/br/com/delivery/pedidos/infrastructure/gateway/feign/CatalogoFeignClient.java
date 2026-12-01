package br.com.delivery.pedidos.infrastructure.gateway.feign;

import br.com.delivery.pedidos.api.dto.ProdutoCatalogoResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "catalogo-service", url = "${catalogo-service.base-url}")
public interface CatalogoFeignClient {

    @GetMapping("/catalogo/produtos/{id}")
    ProdutoCatalogoResponse buscarProduto(@PathVariable("id") Long produtoId);
}
