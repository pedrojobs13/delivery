package br.com.delivery.pedidos.infrastructure.gateway.impl;

import br.com.delivery.pedidos.domain.Pedido;
import br.com.delivery.pedidos.domain.SincronizacaoFalhouException;
import br.com.delivery.pedidos.infrastructure.gateway.DadosConsultaFeignClient;
import br.com.delivery.pedidos.infrastructure.gateway.dto.PedidoCopiaRequest;
import br.com.delivery.pedidos.infrastructure.gateway.dto.ProdutoCopiaRequest;
import feign.FeignException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class DadosConsultaGatewayImplTest {

    private DadosConsultaFeignClient feignClient;
    private DadosConsultaGatewayImpl gateway;

    @BeforeEach
    void setUp() {
        feignClient = mock(DadosConsultaFeignClient.class);
        gateway = new DadosConsultaGatewayImpl(feignClient);
    }

    @Test
    void enviaACopiaParaOIdDoPedido() {
        Pedido pedido = new Pedido();
        pedido.setId(7L);
        pedido.setClienteNome("Marlon");

        gateway.atualizarPedido(pedido);

        ArgumentCaptor<PedidoCopiaRequest> copia = ArgumentCaptor.forClass(PedidoCopiaRequest.class);
        verify(feignClient).atualizarPedido(eq(7L), copia.capture());
        assertThat(copia.getValue().clienteNome()).isEqualTo("Marlon");
        assertThat(copia.getValue().situacao()).isEqualTo("NOVO");
    }

    @Test
    void falhaDoServicoDeConsultaViraSincronizacaoFalhou() {
        Pedido pedido = new Pedido();
        pedido.setId(7L);
        doThrow(mock(FeignException.class)).when(feignClient).atualizarPedido(eq(7L), any());

        assertThatThrownBy(() -> gateway.atualizarPedido(pedido))
                .isInstanceOf(SincronizacaoFalhouException.class)
                .hasMessageContaining("7")
                .hasCauseInstanceOf(FeignException.class);
    }

    @Test
    void enviaOCatalogoInteiro() {
        List<ProdutoCopiaRequest> produtos = List.of(
                new ProdutoCopiaRequest(101L, "X-salada", "Hambúrguer", new BigDecimal("29.90"), null, true),
                new ProdutoCopiaRequest(205L, "Batata frita", "Porção", new BigDecimal("15.00"), null, false)
        );

        gateway.atualizarCatalogo(produtos);

        verify(feignClient).atualizarCatalogo(produtos);
    }

    @Test
    void falhaAoEnviarCatalogoViraSincronizacaoFalhou() {
        doThrow(mock(FeignException.class)).when(feignClient).atualizarCatalogo(anyList());

        assertThatThrownBy(() -> gateway.atualizarCatalogo(List.of()))
                .isInstanceOf(SincronizacaoFalhouException.class)
                .hasMessageContaining("catálogo");
    }
}
