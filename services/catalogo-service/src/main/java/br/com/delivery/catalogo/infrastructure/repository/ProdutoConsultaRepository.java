package br.com.delivery.catalogo.infrastructure.repository;

import br.com.delivery.catalogo.domain.PedidoConsulta;
import br.com.delivery.catalogo.domain.SituacaoPedido;
import br.com.delivery.catalogo.domain.model.ProdutoConsulta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProdutoConsultaRepository extends JpaRepository<ProdutoConsulta, Long> {

    List<ProdutoConsulta> findByDisponivelTrue();

    List<ProdutoConsulta>
    findByDisponivelTrueAndNomeContainingIgnoreCase(String nome);

    Optional<ProdutoConsulta> findByIdAndDisponivelTrue(Long id);

    @Query("""
    select p from PedidoConsulta p
    where (:situacao is null or p.situacao = :situacao)
      and (:pago is null or p.pago = :pago)
    """)
    List<PedidoConsulta> filtrar(
            @Param("situacao") SituacaoPedido situacao,
            @Param("pago") Boolean pago
    );
}