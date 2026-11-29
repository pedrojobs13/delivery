package br.com.delivery.pedidos.service;

import br.com.delivery.pedidos.api.dto.CriarItemPedidoRequest;
import br.com.delivery.pedidos.api.dto.CriarPedidoRequest;
import br.com.delivery.pedidos.api.dto.PedidoResponse;
import br.com.delivery.pedidos.domain.*;
import br.com.delivery.pedidos.infrastructure.gateway.PedidoConsultaConversor;
import br.com.delivery.pedidos.infrastructure.gateway.PedidoConsultaFeignClient;
import br.com.delivery.pedidos.repository.PedidoRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
@Slf4j
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final CatalogoGateway catalogoGateway;
    private final PedidoConsultaFeignClient pedidoConsultaFeignClient;
    private final ApplicationEventPublisher eventos;

    @Transactional
    public PedidoResponse criarPedido(CriarPedidoRequest request) {
        Pedido pedido = Pedido.builder()
                .clienteNome(request.clienteNome())
                .enderecoEntrega(request.enderecoEntrega())
                .status(StatusPedido.PENDENTE)
                .pago(false)
                .build();

        for (CriarItemPedidoRequest itemRequest : request.itens()) {

            log.info("Produto encontrado no catálogo: " + itemRequest.produtoId());
            var produto = catalogoGateway.buscarProduto(itemRequest.produtoId());

            if (produto == null) {
                throw new NoSuchElementException(
                        "Produto não encontrado: " + itemRequest.produtoId()
                );
            }

            if (!produto.disponivel()) {
                throw new IllegalArgumentException(
                        "Produto indisponível: " + produto.nome()
                );
            }

            ItemPedido item = ItemPedido.builder()
                    .produtoId(produto.id())
                    .nomeProduto(produto.nome())
                    .quantidade(itemRequest.quantidade())
                    .precoUnitario(itemRequest.precoUnitario())
                    .build();
            pedido.adicionarItem(item);
        }

        Pedido salvo = pedidoRepository.save(pedido);
        PedidoResponse resposta = PedidoResponse.from(salvo);
        eventos.publishEvent(new PedidoAtualizadoParaConsulta(resposta));
        return resposta;
    }

    @Transactional
    public PedidoResponse simularPagamento(Long pedidoId, FormaPagamento formaPagamento) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new NoSuchElementException("Pedido não encontrado com ID: " + pedidoId));

        pedido.marcarComoPago(formaPagamento);
        Pedido salvo = pedidoRepository.save(pedido);
        PedidoResponse resposta = PedidoResponse.from(salvo);
        eventos.publishEvent(new PedidoAtualizadoParaConsulta(resposta));
        return resposta;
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
        try {
            pedidoConsultaFeignClient.atualizarPedido(pedidoId, PedidoConsultaConversor.converter(pedido));
        } catch (FeignException ex) {
            throw new FalhaSincronizacaoException(ex);
        }
    }

    @Transactional
    public PedidoResponse cancelar(Long pedidoId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new NoSuchElementException("Pedido não encontrado com ID: " + pedidoId));
        pedido.cancelar();
        PedidoResponse resposta = PedidoResponse.from(pedidoRepository.save(pedido));
        eventos.publishEvent(new PedidoAtualizadoParaConsulta(resposta));
        return resposta;
    }

    @Transactional
    public PedidoResponse avancarSituacao(Long pedidoId, StatusPedido novaSituacao) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new NoSuchElementException("Pedido não encontrado com ID: " + pedidoId));
        pedido.avancarSituacao(novaSituacao);
        PedidoResponse resposta = PedidoResponse.from(pedidoRepository.save(pedido));
        eventos.publishEvent(new PedidoAtualizadoParaConsulta(resposta));
        return resposta;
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
