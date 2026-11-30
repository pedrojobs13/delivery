package br.com.delivery.pedidos.service;

import br.com.delivery.pedidos.api.dto.CriarItemPedidoRequest;
import br.com.delivery.pedidos.api.dto.CriarPedidoRequest;
import br.com.delivery.pedidos.api.dto.PedidoResponse;
import br.com.delivery.pedidos.domain.*;
import br.com.delivery.pedidos.api.dto.ItemPedidoResponse;
import br.com.delivery.pedidos.infrastructure.gateway.ItemConsultaEnvio;
import br.com.delivery.pedidos.infrastructure.gateway.PedidoConsultaEnvio;
import br.com.delivery.pedidos.infrastructure.gateway.PedidoConsultaFeignClient;
import br.com.delivery.pedidos.repository.PedidoRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.ArrayList;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
@Slf4j
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final CatalogoGateway catalogoGateway;
    private final PedidoConsultaFeignClient pedidoConsultaFeignClient;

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

    @Transactional(readOnly = true)
    public PedidoResponse buscarPorId(Long pedidoId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new NoSuchElementException("Pedido não encontrado com ID: " + pedidoId));
        return PedidoResponse.from(pedido);
    }

    @Transactional(readOnly = true)
    public void sincronizar(Long pedidoId) {
        PedidoResponse pedido = buscarPorId(pedidoId);
        List<ItemConsultaEnvio> itens = new ArrayList<>();
        for (ItemPedidoResponse item : pedido.itens()) {
            itens.add(new ItemConsultaEnvio(item.produtoId(), item.nomeProduto(),
                    item.quantidade(), item.precoUnitario(), item.subtotal()));
        }
        PedidoConsultaEnvio dados = new PedidoConsultaEnvio(
                pedido.criadoEm(), null, pedido.clienteNome(), pedido.enderecoEntrega(),
                pedido.status(), pedido.pago(), pedido.formaPagamento(), pedido.valorTotal(), itens);
        try {
            pedidoConsultaFeignClient.atualizarPedido(pedidoId, dados);
        } catch (FeignException ex) {
            throw new FalhaSincronizacaoException(ex);
        }
    }

    @Transactional
    public PedidoResponse cancelar(Long pedidoId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new NoSuchElementException("Pedido não encontrado com ID: " + pedidoId));
        pedido.cancelar();
        return PedidoResponse.from(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponse alterarSituacao(Long pedidoId, StatusPedido novaSituacao) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new NoSuchElementException("Pedido não encontrado com ID: " + pedidoId));
        pedido.alterarSituacao(novaSituacao);
        return PedidoResponse.from(pedidoRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listar(StatusPedido status, Boolean pago) {
        List<Pedido> pedidos;
        if (status != null && pago != null) {
            pedidos = pedidoRepository.findByStatusAndPago(status, pago);
        } else if (status != null) {
            pedidos = pedidoRepository.findByStatus(status);
        } else if (pago != null) {
            pedidos = pedidoRepository.findByPago(pago);
        } else {
            pedidos = pedidoRepository.findAll();
        }
        return pedidos.stream().map(PedidoResponse::from).toList();
    }
}
