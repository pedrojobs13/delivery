package br.com.delivery.pedidos.infrastructure.gateway.impl;

import br.com.delivery.pedidos.domain.DadosConsultaGateway;
import br.com.delivery.pedidos.domain.Pedido;
import br.com.delivery.pedidos.domain.SincronizacaoFalhouException;
import br.com.delivery.pedidos.infrastructure.gateway.DadosConsultaFeignClient;
import br.com.delivery.pedidos.infrastructure.gateway.dto.PedidoCopiaRequest;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class DadosConsultaGatewayImpl implements DadosConsultaGateway {

    private final DadosConsultaFeignClient feignClient;

    @Override
    public void atualizarPedido(Pedido pedido) {
        try {
            feignClient.atualizarPedido(pedido.getId(), PedidoCopiaRequest.from(pedido));
            log.info("Cópia do pedido {} enviada ao serviço de consulta.", pedido.getId());
        } catch (FeignException e) {
            // FeignException cobre resposta 4xx/5xx e também serviço fora do ar (status -1).
            log.warn("Falha ao enviar a cópia do pedido {} (status {}).", pedido.getId(), e.status());
            throw new SincronizacaoFalhouException(pedido.getId(), e);
        }
    }
}
