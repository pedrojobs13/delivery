package br.com.delivery.catalogo.domain;

public enum SituacaoPedido {
    PENDENTE,
    CONFIRMADO,
    NOVO,
    EM_PREPARO,
    PRONTO_PARA_ENTREGA,
    EM_ROTA_ENTREGA,
    SAIU_PARA_ENTREGA,
    ENTREGUE,
    CANCELADO
}
