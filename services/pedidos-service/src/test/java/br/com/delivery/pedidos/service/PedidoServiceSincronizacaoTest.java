package br.com.delivery.pedidos.service;

import br.com.delivery.pedidos.domain.CatalogoGateway;
import br.com.delivery.pedidos.domain.DadosConsultaGateway;
import br.com.delivery.pedidos.domain.FormaPagamento;
import br.com.delivery.pedidos.domain.Pedido;
import br.com.delivery.pedidos.domain.PedidoAlteradoEvent;
import br.com.delivery.pedidos.domain.StatusPedido;
import br.com.delivery.pedidos.repository.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Parte da L6 no PedidoService: reenvio manual e publicação do evento de alteração.
 */
class PedidoServiceSincronizacaoTest {

    private PedidoRepository repository;
    private DadosConsultaGateway dadosConsulta;
    private ApplicationEventPublisher eventos;
    private PedidoService service;

    @BeforeEach
    void setUp() {
        repository = mock(PedidoRepository.class);
        dadosConsulta = mock(DadosConsultaGateway.class);
        eventos = mock(ApplicationEventPublisher.class);
        service = new PedidoService(repository, mock(CatalogoGateway.class), dadosConsulta, eventos);
        when(repository.save(any(Pedido.class))).thenAnswer(chamada -> chamada.getArgument(0));
    }

    @Test
    void sincronizarEnviaOPedidoAtual() {
        Pedido pedido = pedido(7L);
        when(repository.findComItensById(7L)).thenReturn(Optional.of(pedido));

        service.sincronizar(7L);

        verify(dadosConsulta).atualizarPedido(pedido);
    }

    @Test
    void sincronizarPedidoInexistenteNaoChamaOServicoDeConsulta() {
        when(repository.findComItensById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.sincronizar(999L))
                .isInstanceOf(NoSuchElementException.class);
        verifyNoInteractions(dadosConsulta);
    }

    @Test
    void pagarPublicaOEvento() {
        when(repository.findById(7L)).thenReturn(Optional.of(pedido(7L)));

        service.simularPagamento(7L, FormaPagamento.PIX);

        verify(eventos).publishEvent(new PedidoAlteradoEvent(7L));
    }

    @Test
    void cancelarPublicaOEvento() {
        when(repository.findById(7L)).thenReturn(Optional.of(pedido(7L)));

        service.cancelar(7L);

        verify(eventos).publishEvent(new PedidoAlteradoEvent(7L));
    }

    @Test
    void mudarSituacaoPublicaOEvento() {
        Pedido pago = pedido(7L);
        pago.marcarComoPago(FormaPagamento.PIX);
        when(repository.findById(7L)).thenReturn(Optional.of(pago));

        service.alterarSituacao(7L, StatusPedido.EM_PREPARO);

        verify(eventos).publishEvent(new PedidoAlteradoEvent(7L));
    }

    @Test
    void operacaoRecusadaNaoPublicaEvento() {
        when(repository.findById(7L)).thenReturn(Optional.of(pedido(7L)));

        // pedido não pago não pode entrar em preparo
        assertThatThrownBy(() -> service.alterarSituacao(7L, StatusPedido.EM_PREPARO))
                .isInstanceOf(IllegalStateException.class);
        verify(eventos, never()).publishEvent(any(Object.class));
    }

    @Test
    void operacoesNaoChamamOServicoDeConsultaDiretamente() {
        when(repository.findById(7L)).thenReturn(Optional.of(pedido(7L)));

        service.cancelar(7L);

        // o envio é feito pelo listener depois do commit, nunca dentro da transação
        verifyNoInteractions(dadosConsulta);
    }

    private static Pedido pedido(Long id) {
        Pedido pedido = new Pedido();
        pedido.setId(id);
        pedido.setClienteNome("Marlon");
        pedido.setEnderecoEntrega("Rua A, 10");
        return pedido;
    }
}
