package br.com.delivery.pedidos.api.dto;

import br.com.delivery.pedidos.domain.StatusPedido;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public record PedidoConsultaEnvio(
        LocalDateTime dataHora,
        Long clienteId,
        String clienteNome,
        String enderecoEntrega,
        String situacao,
        Boolean pago,
        String formaPagamento,
        Double total,
        List<ItemConsultaEnvio> itens
) {


}