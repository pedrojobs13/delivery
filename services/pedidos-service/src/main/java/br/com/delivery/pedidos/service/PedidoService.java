package br.com.delivery.pedidos.service;

import br.com.delivery.pedidos.api.dto.CriarItemPedidoRequest;
import br.com.delivery.pedidos.api.dto.CriarPedidoRequest;
import br.com.delivery.pedidos.api.dto.PedidoResponse;
import br.com.delivery.pedidos.domain.*;
import br.com.delivery.pedidos.infrastructure.gateway.CatalogoGateway;
import br.com.delivery.pedidos.infrastructure.gateway.PedidoConsultaGateway;
import br.com.delivery.pedidos.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
@Slf4j
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final CatalogoGateway catalogoGateway;
    private final PedidoConsultaGateway consultaGateway;

    @Transactional
    public PedidoResponse criarPedido(CriarPedidoRequest request) {
        Pedido pedido = new Pedido();
        pedido.setClienteNome(request.clienteNome());
        pedido.setEnderecoEntrega(request.enderecoEntrega());

        for (CriarItemPedidoRequest itemRequest : request.itens()) {

            var produto = catalogoGateway.buscarProduto(itemRequest.produtoId());
            log.info("Produto encontrado no catálogo: {}", produto.id());
            if (produto.precoVenda().compareTo(itemRequest.precoUnitario()) != 0) {
                throw new IllegalArgumentException(
                        "Preço divergente para o produto " + produto.nome()
                );
            }

            ItemPedido item = ItemPedido.builder()
                    .produtoId(produto.id())
                    .nomeProduto(produto.nome())
                    .quantidade(itemRequest.quantidade())
                    .precoUnitario(produto.precoVenda())
                    .build();
            pedido.adicionarItem(item);
        }

        Pedido salvo = pedidoRepository.save(pedido);
        return PedidoResponse.from(salvo);
    }

    @Transactional
    public PedidoResponse simularPagamento(Long pedidoId, FormaPagamento formaPagamento) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new NoSuchElementException("Pedido não encontrado com ID: " + pedidoId));

        pedido.marcarComoPago(formaPagamento);
        Pedido salvo = pedidoRepository.save(pedido);
        return PedidoResponse.from(salvo);
    }


    @Transactional
    public PedidoResponse cancelar(Long pedidoId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new NoSuchElementException("Pedido não encontrado com ID: " + pedidoId));
        pedido.cancelar();
        return PedidoResponse.from(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponse avancarSituacao(Long pedidoId, StatusPedido novaSituacao) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new NoSuchElementException("Pedido não encontrado com ID: " + pedidoId));
        pedido.avancarSituacao(novaSituacao);
        return PedidoResponse.from(pedidoRepository.save(pedido));
    }


    public void sincronizarCopia(PedidoResponse pedido) {
        log.warn("Sincronizando pedido: {}", pedido);
        consultaGateway.atualizar(pedido);
    }
}
