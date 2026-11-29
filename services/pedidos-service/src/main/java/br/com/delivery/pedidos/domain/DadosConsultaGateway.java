package br.com.delivery.pedidos.domain;

/**
 * Porta de saída para o serviço de consulta (catalogo-service).
 * O PedidoService depende só desta interface; o HTTP fica na infraestrutura.
 */
public interface DadosConsultaGateway {

    /**
     * Envia a cópia atual do pedido para o serviço de consulta.
     *
     * @throws SincronizacaoFalhouException se o serviço de consulta recusar ou estiver indisponível
     */
    void atualizarPedido(Pedido pedido);
}
