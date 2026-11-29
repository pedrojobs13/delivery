package br.com.delivery.pedidos.domain;

import br.com.delivery.pedidos.infrastructure.gateway.dto.ProdutoCopiaRequest;

import java.util.List;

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

    /**
     * Substitui o catálogo inteiro no serviço de consulta, inclusive produtos indisponíveis.
     * PROVISÓRIO: recebe o DTO porque o pedidos-service ainda não tem a entidade Produto (L1).
     * Quando ela existir, trocar para List<Produto> e converter no adaptador.
     *
     * @throws SincronizacaoFalhouException se o serviço de consulta recusar ou estiver indisponível
     */
    void atualizarCatalogo(List<ProdutoCopiaRequest> produtos);
}
