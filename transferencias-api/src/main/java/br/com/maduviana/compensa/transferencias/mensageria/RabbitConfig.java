package br.com.maduviana.compensa.transferencias.mensageria;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "compensa.eventos";
    public static final String ROTA_TRANSFERENCIA_CRIADA = "transferencia.criada";
    public static final String ROTA_CICLO_FECHADO = "ciclo.fechado";
    public static final String FILA_CICLO_FECHADO = "transferencias.ciclo-fechado";
    private static final String DLQ_CICLO_FECHADO = FILA_CICLO_FECHADO + ".dlq";

    @Bean
    TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    Queue filaCicloFechado() {
        return QueueBuilder.durable(FILA_CICLO_FECHADO)
                .deadLetterExchange("")
                .deadLetterRoutingKey(DLQ_CICLO_FECHADO)
                .build();
    }

    @Bean
    Queue dlqCicloFechado() {
        return QueueBuilder.durable(DLQ_CICLO_FECHADO).build();
    }

    @Bean
    Binding bindingCicloFechado(Queue filaCicloFechado, TopicExchange exchange) {
        return BindingBuilder.bind(filaCicloFechado).to(exchange).with(ROTA_CICLO_FECHADO);
    }

    @Bean
    MessageConverter conversorJson() {
        return new Jackson2JsonMessageConverter();
    }
}
