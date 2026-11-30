package br.com.delivery.pedidos.service;

import br.com.delivery.pedidos.domain.PedidoAlteradoEvent;
import br.com.delivery.pedidos.domain.SincronizacaoFalhouException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SincronizacaoPedidoListenerTest {

    private PedidoService pedidoService;
    private SincronizacaoPedidoListener listener;

    @BeforeEach
    void setUp() {
        pedidoService = mock(PedidoService.class);
        listener = new SincronizacaoPedidoListener(pedidoService);
    }

    @Test
    void sincronizaOPedidoDoEvento() {
        listener.aoAlterarPedido(new PedidoAlteradoEvent(7L));

        verify(pedidoService).sincronizar(7L);
    }

    @Test
    void falhaDoServicoDeConsultaNaoPropaga() {
        doThrow(new SincronizacaoFalhouException(7L, null)).when(pedidoService).sincronizar(7L);

        // o pedido já foi salvo; a falha só vai para o log e a cópia pode ser reenviada
        assertThatCode(() -> listener.aoAlterarPedido(new PedidoAlteradoEvent(7L)))
                .doesNotThrowAnyException();
    }

    @Test
    void pedidoQueSumiuNaoPropaga() {
        doThrow(new NoSuchElementException("sumiu")).when(pedidoService).sincronizar(7L);

        assertThatCode(() -> listener.aoAlterarPedido(new PedidoAlteradoEvent(7L)))
                .doesNotThrowAnyException();
    }
}
