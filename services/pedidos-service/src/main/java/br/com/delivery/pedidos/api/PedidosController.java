package br.com.delivery.pedidos.api;

import br.com.delivery.pedidos.api.dto.CriarPedidoRequest;
import br.com.delivery.pedidos.api.dto.PagamentoRequest;
import br.com.delivery.pedidos.api.dto.PedidoResponse;
import br.com.delivery.pedidos.api.dto.SituacaoRequest;
import br.com.delivery.pedidos.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pedidos")
@RequiredArgsConstructor
public class PedidosController {

    private final PedidoService pedidoService;


    @PostMapping
    public ResponseEntity<PedidoResponse> criarPedido(@Valid @RequestBody CriarPedidoRequest request) {
        PedidoResponse response = pedidoService.criarPedido(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/pagar")
    public ResponseEntity<PedidoResponse> pagarPedido(
            @PathVariable Long id,
            @Valid @RequestBody PagamentoRequest request
    ) {
        PedidoResponse response = pedidoService.simularPagamento(id, request.formaPagamento());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/sincronizar")
    public ResponseEntity<Void> sincronizar(@PathVariable Long id) {
        pedidoService.sincronizar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/avancar-situacao")
    public ResponseEntity<PedidoResponse> avancarSituacao(
            @PathVariable Long id, @Valid @RequestBody SituacaoRequest request) {
        return ResponseEntity.ok(pedidoService.avancarSituacao(id, request.situacao()));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<PedidoResponse> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.cancelar(id));
    }
}
