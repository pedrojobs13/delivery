package br.com.delivery.pedidos.service;

import br.com.delivery.pedidos.api.dto.PedidoResponse;
import br.com.delivery.pedidos.infrastructure.gateway.PedidoConsultaConversor;
import br.com.delivery.pedidos.infrastructure.gateway.PedidoConsultaFeignClient;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class SincronizacaoPedidoListener {

    private final PedidoConsultaFeignClient pedidoConsultaFeignClient;

    @TransactionalEventListener
    public void aoAtualizarPedido(PedidoAtualizadoParaConsulta evento) {
        PedidoResponse pedido = evento.pedido();
        try {
            pedidoConsultaFeignClient.atualizarPedido(pedido.id(), PedidoConsultaConversor.converter(pedido));
        } catch (FeignException ex) {
            log.error("Falha ao sincronizar o pedido {}. É necessário reenviar manualmente.", pedido.id(), ex);
        }
    }
}
