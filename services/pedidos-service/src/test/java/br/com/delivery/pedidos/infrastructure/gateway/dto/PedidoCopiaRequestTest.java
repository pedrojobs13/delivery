package br.com.delivery.pedidos.infrastructure.gateway.dto;

import br.com.delivery.pedidos.domain.FormaPagamento;
import br.com.delivery.pedidos.domain.ItemPedido;
import br.com.delivery.pedidos.domain.Pedido;
import br.com.delivery.pedidos.domain.StatusPedido;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PedidoCopiaRequestTest {

    @ParameterizedTest(name = "{0} vira {1}")
    @CsvSource({
            "PENDENTE, NOVO",
            "CONFIRMADO, NOVO",
            "EM_PREPARO, EM_PREPARO",
            "SAIU_PARA_ENTREGA, EM_ROTA_ENTREGA",
            "ENTREGUE, ENTREGUE",
            "CANCELADO, CANCELADO"
    })
    void converteStatusDoPedidoParaSituacaoDaConsulta(StatusPedido status, String situacaoEsperada) {
        assertThat(PedidoCopiaRequest.paraSituacao(status)).isEqualTo(situacaoEsperada);
    }

    @Test
    void statusNuloViraSituacaoNula() {
        assertThat(PedidoCopiaRequest.paraSituacao(null)).isNull();
    }

    @Test
    void montaACopiaComOsCamposQueOReceptorEspera() {
        Pedido pedido = new Pedido();
        pedido.setId(7L);
        pedido.setClienteNome("Marlon");
        pedido.setEnderecoEntrega("Rua A, 10");
        pedido.adicionarItem(item(101L, "X-salada", 2, "29.90"));
        pedido.adicionarItem(item(205L, "Batata frita", 1, "15.00"));
        pedido.marcarComoPago(FormaPagamento.PIX);

        PedidoCopiaRequest copia = PedidoCopiaRequest.from(pedido);

        assertThat(copia.clienteNome()).isEqualTo("Marlon");
        assertThat(copia.enderecoEntrega()).isEqualTo("Rua A, 10");
        assertThat(copia.situacao()).isEqualTo("NOVO"); // pago continua NOVO até iniciar o preparo
        assertThat(copia.pago()).isTrue();
        assertThat(copia.formaPagamento()).isEqualTo("PIX");
        assertThat(copia.total()).isEqualByComparingTo("74.80");
        assertThat(copia.dataHora()).isEqualTo(pedido.getCriadoEm());
        assertThat(copia.itens()).hasSize(2);
        assertThat(copia.itens().get(0).produtoId()).isEqualTo(101L);
        assertThat(copia.itens().get(0).produtoNome()).isEqualTo("X-salada");
        assertThat(copia.itens().get(0).subtotal()).isEqualByComparingTo("59.80");
    }

    @Test
    void pedidoNaoPagoVaiSemFormaDePagamento() {
        Pedido pedido = new Pedido();
        pedido.setId(8L);

        PedidoCopiaRequest copia = PedidoCopiaRequest.from(pedido);

        assertThat(copia.formaPagamento()).isNull();
        assertThat(copia.pago()).isFalse();
        assertThat(copia.itens()).isEmpty();
    }

    private static ItemPedido item(Long produtoId, String nome, int quantidade, String preco) {
        ItemPedido item = new ItemPedido();
        item.setProdutoId(produtoId);
        item.setNomeProduto(nome);
        item.setQuantidade(quantidade);
        item.setPrecoUnitario(new BigDecimal(preco));
        return item;
    }
}
