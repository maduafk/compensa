package br.com.maduviana.compensa.compensacao.mensageria;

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
    public static final String FILA_TRANSFERENCIA_CRIADA = "compensacao.transferencia-criada";
    public static final String DLQ_TRANSFERENCIA_CRIADA = FILA_TRANSFERENCIA_CRIADA + ".dlq";

    @Bean
    TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    Queue filaTransferenciaCriada() {
        return QueueBuilder.durable(FILA_TRANSFERENCIA_CRIADA)
                .deadLetterExchange("")
                .deadLetterRoutingKey(DLQ_TRANSFERENCIA_CRIADA)
                .build();
    }

    // mensagem que deu erro 3x para aqui, aí da pra ver o que aconteceu sem travar a fila
    @Bean
    Queue dlqTransferenciaCriada() {
        return QueueBuilder.durable(DLQ_TRANSFERENCIA_CRIADA).build();
    }

    @Bean
    Binding bindingTransferenciaCriada(Queue filaTransferenciaCriada, TopicExchange exchange) {
        return BindingBuilder.bind(filaTransferenciaCriada).to(exchange).with(ROTA_TRANSFERENCIA_CRIADA);
    }

    @Bean
    MessageConverter conversorJson() {
        return new Jackson2JsonMessageConverter();
    }
}
