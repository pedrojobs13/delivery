package br.com.delivery.pedidos.infrastructure.gateway.feign;

import br.com.delivery.pedidos.api.dto.PedidoConsultaEnvio;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "pedido-consulta", url = "${catalogo-service.base-url}")
public interface PedidoConsultaFeignClient {
    @PutMapping("/pedidos/internal/{id}")
    void atualizar(
            @PathVariable("id") Long id,
            @RequestBody PedidoConsultaEnvio dados
    );
}
