package br.com.delivery.pedidos.api;

import br.com.delivery.pedidos.domain.SincronizacaoFalhouException;
import br.com.delivery.pedidos.service.PedidoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.NoSuchElementException;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testa a rota POST /pedidos/{id}/sincronizar de ponta a ponta no controller:
 * do caminho HTTP até o código de status devolvido pelo GlobalExceptionHandler.
 * Usa MockMvc "standalone", sem subir o Spring, o banco ou o Feign.
 */
class SincronizarPedidoControllerTest {

    private PedidoService pedidoService;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        pedidoService = mock(PedidoService.class);
        mvc = MockMvcBuilders
                .standaloneSetup(new PedidosController(pedidoService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void devolve204QuandoACopiaEhEnviada() throws Exception {
        mvc.perform(post("/pedidos/42/sincronizar"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(pedidoService).sincronizar(42L);
    }

    @Test
    void devolve404QuandoOPedidoNaoExiste() throws Exception {
        doThrow(new NoSuchElementException("Pedido 999 não encontrado"))
                .when(pedidoService).sincronizar(999L);

        mvc.perform(post("/pedidos/999/sincronizar"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Pedido 999 não encontrado"));
    }

    @Test
    void devolve503QuandoOServicoDeConsultaEstaFora() throws Exception {
        doThrow(new SincronizacaoFalhouException(42L, new RuntimeException("Connection refused")))
                .when(pedidoService).sincronizar(42L);

        mvc.perform(post("/pedidos/42/sincronizar"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.erro")
                        .value("Não foi possível sincronizar o pedido 42 com o serviço de consulta."));
    }

    @Test
    void devolve400QuandoOIdNaoEhNumero() throws Exception {
        mvc.perform(post("/pedidos/abc/sincronizar"))
                .andExpect(status().isBadRequest());
    }
}
