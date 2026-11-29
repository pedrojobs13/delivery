package br.com.delivery.pedidos;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Liga o @Async usado no envio da cópia do pedido (L6).
 */
@Configuration
@EnableAsync
public class AsyncConfig {
}
