package br.com.delivery.pedidos.infrastructure.gateway.impl;

import br.com.delivery.pedidos.domain.DadosConsultaGateway;
import br.com.delivery.pedidos.domain.Pedido;
import br.com.delivery.pedidos.domain.SincronizacaoFalhouException;
import br.com.delivery.pedidos.infrastructure.gateway.DadosConsultaFeignClient;
import br.com.delivery.pedidos.infrastructure.gateway.dto.PedidoCopiaRequest;
import br.com.delivery.pedidos.infrastructure.gateway.dto.ProdutoCopiaRequest;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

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

    @Override
    public void atualizarCatalogo(List<ProdutoCopiaRequest> produtos) {
        try {
            feignClient.atualizarCatalogo(produtos);
            log.info("Catálogo com {} produto(s) enviado ao serviço de consulta.", produtos.size());
        } catch (FeignException e) {
            log.warn("Falha ao enviar o catálogo (status {}).", e.status());
            throw new SincronizacaoFalhouException("Não foi possível enviar o catálogo ao serviço de consulta.", e);
        }
    }
}
