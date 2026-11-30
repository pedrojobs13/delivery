package br.com.delivery.pedidos.service;

import feign.FeignException;

public class FalhaSincronizacaoException extends RuntimeException {
    public FalhaSincronizacaoException(FeignException causa) {
        super("Não foi possível sincronizar o pedido com o serviço de Consultas. Tente novamente.", causa);
    }
}
