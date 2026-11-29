package br.com.delivery.pedidos.service;

import br.com.delivery.pedidos.domain.PedidoAlteradoEvent;
import br.com.delivery.pedidos.domain.SincronizacaoFalhouException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.NoSuchElementException;

/**
 * Envia a cópia do pedido ao serviço de consulta depois que a gravação foi confirmada.
 *
 * AFTER_COMMIT: só roda se a transação deu certo; em rollback, nada é enviado.
 * Async: roda em outra thread, depois que a conexão do banco foi liberada.
 * Com SQLite e pool de uma conexão, isso evita segurar o banco durante o HTTP,
 * e a resposta ao cliente não espera o outro serviço.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SincronizacaoPedidoListener {

    private final PedidoService pedidoService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void aoAlterarPedido(PedidoAlteradoEvent evento) {
        try {
            pedidoService.sincronizar(evento.pedidoId());
        } catch (SincronizacaoFalhouException | NoSuchElementException e) {
            // O pedido continua salvo; a cópia pode ser reenviada com POST /pedidos/{id}/sincronizar.
            log.warn("Cópia do pedido {} não enviada: {}", evento.pedidoId(), e.getMessage());
        }
    }
}
