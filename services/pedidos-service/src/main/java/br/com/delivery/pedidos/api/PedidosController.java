package br.com.delivery.pedidos.api;

import br.com.delivery.pedidos.api.dto.CriarPedidoRequest;
import br.com.delivery.pedidos.api.dto.PagamentoRequest;
import br.com.delivery.pedidos.api.dto.PedidoResponse;
import br.com.delivery.pedidos.api.dto.SituacaoRequest;
import br.com.delivery.pedidos.domain.StatusPedido;
import br.com.delivery.pedidos.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pedidos")
@RequiredArgsConstructor
public class PedidosController {

    private final PedidoService pedidoService;


    @PostMapping
    public ResponseEntity<PedidoResponse> criarPedido(@Valid @RequestBody CriarPedidoRequest request) {
        PedidoResponse resposta = pedidoService.criarPedido(request);
        pedidoService.sincronizarCopia(resposta);
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

//    @GetMapping("/{id}")
//    public ResponseEntity<PedidoResponse> buscarPorId(@PathVariable Long id) {
//        return ResponseEntity.ok(pedidoService.buscarPorId(id));
//    }
//
//    @GetMapping
//    public ResponseEntity<List<PedidoResponse>> listar(
//            @RequestParam(required = false) StatusPedido status,
//            @RequestParam(required = false) Boolean pago
//    ) {
//        return ResponseEntity.ok(pedidoService.listar(status, pago));
//    }

    @PostMapping("/{id}/pagar")
    public ResponseEntity<PedidoResponse> pagarPedido(
            @PathVariable Long id,
            @Valid @RequestBody PagamentoRequest request
    ) {
        PedidoResponse resposta = pedidoService.simularPagamento(
                id, request.formaPagamento()
        );
        pedidoService.sincronizarCopia(resposta);
        return ResponseEntity.ok(resposta);
    }

    @PatchMapping("/{id}/situacao")
    public ResponseEntity<PedidoResponse> alterarSituacao(
            @PathVariable Long id, @Valid @RequestBody SituacaoRequest request) {
        PedidoResponse resposta = pedidoService.alterarSituacao(
                id, request.situacao()
        );
        pedidoService.sincronizarCopia(resposta);
        return ResponseEntity.ok(resposta);
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<PedidoResponse> cancelar(@PathVariable Long id) {
        PedidoResponse resposta = pedidoService.cancelar(id);
        pedidoService.sincronizarCopia(resposta);
        return ResponseEntity.ok(resposta);
    }
}
