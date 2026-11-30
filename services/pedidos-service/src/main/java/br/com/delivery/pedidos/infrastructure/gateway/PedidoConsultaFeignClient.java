package br.com.delivery.pedidos.infrastructure.gateway;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "pedido-consulta", url = "${catalogo-service.base-url}")
public interface PedidoConsultaFeignClient {

    @PutMapping("/pedidos/internal/{id}")
    void atualizarPedido(@PathVariable("id") Long id, @RequestBody PedidoConsultaEnvio dados);
}
