package br.com.delivery.pedidos.domain;

/**
 * A cópia do pedido não chegou ao serviço de consulta.
 * O pedido continua salvo no pedidos-service; a cópia pode ser reenviada depois.
 */
public class SincronizacaoFalhouException extends RuntimeException {

    public SincronizacaoFalhouException(Long pedidoId, Throwable causa) {
        super("Não foi possível sincronizar o pedido " + pedidoId + " com o serviço de consulta.", causa);
    }

    public SincronizacaoFalhouException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
