package br.com.delivery.pedidos.repository;

import br.com.delivery.pedidos.domain.FormaPagamento;
import br.com.delivery.pedidos.domain.Pedido;
import br.com.delivery.pedidos.domain.StatusPedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByStatus(StatusPedido status);

    List<Pedido> findByClienteNomeContainingIgnoreCase(String clienteNome);

    List<Pedido> findByPago(boolean pago);

    List<Pedido> findByFormaPagamento(FormaPagamento formaPagamento);

    List<Pedido> findByStatusAndPago(StatusPedido status, boolean pago);

    /**
     * Busca o pedido já com os itens carregados (L6).
     * Usado na sincronização: o envio HTTP acontece fora de transação,
     * então os itens não podem depender de carregamento LAZY.
     */
    @EntityGraph(attributePaths = "itens")
    Optional<Pedido> findComItensById(Long id);
}
