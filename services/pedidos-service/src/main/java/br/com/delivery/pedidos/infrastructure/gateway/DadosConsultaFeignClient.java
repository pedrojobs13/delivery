package br.com.delivery.pedidos.infrastructure.gateway;

import br.com.delivery.pedidos.infrastructure.gateway.dto.PedidoCopiaRequest;
import br.com.delivery.pedidos.infrastructure.gateway.dto.ProdutoCopiaRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * Mesmo serviço e mesma URL do CatalogoFeignClient, por isso o contextId próprio:
 * sem ele, os dois clients tentariam registrar o bean "catalogo-service" e a aplicação não sobe.
 */
@FeignClient(
        name = "catalogo-service",
        contextId = "dadosConsulta",
        url = "${catalogo-service.base-url}"
)
public interface DadosConsultaFeignClient {

    @PutMapping("/pedidos/internal/{id}")
    void atualizarPedido(@PathVariable("id") Long id, @RequestBody PedidoCopiaRequest copia);

    @PutMapping("/catalogo/produtos/internal")
    void atualizarCatalogo(@RequestBody List<ProdutoCopiaRequest> produtos);
}
