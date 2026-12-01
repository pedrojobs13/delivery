package br.com.delivery.pedidos.infrastructure.gateway.impl;

import br.com.delivery.pedidos.api.dto.PedidoConsultaEnvio;
import br.com.delivery.pedidos.api.dto.PedidoResponse;
import br.com.delivery.pedidos.infrastructure.gateway.feign.PedidoConsultaFeignClient;
import br.com.delivery.pedidos.infrastructure.gateway.PedidoConsultaGateway;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import br.com.delivery.pedidos.infrastructure.gateway.mapper.PedidoConsultaMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class PedidoConsultaGatewayImpl implements PedidoConsultaGateway {
    private final PedidoConsultaFeignClient feignClient;

    @Override
    public void atualizar(PedidoResponse pedido) {
        PedidoConsultaEnvio copia = PedidoConsultaMapper.paraEnvio(pedido);

        try {
            feignClient.atualizar(pedido.id(), copia);
        } catch (FeignException ex) {
            log.warn("Pedido {} salvo, mas a cópia não foi sincronizada.",
                    pedido.id(), ex);
        }
    }
}
