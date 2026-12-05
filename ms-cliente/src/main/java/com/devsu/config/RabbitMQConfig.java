package com.devsu.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "cliente.exchange";

    public static final String QUEUE = "cliente.queue";

    public static final String ROUTING_KEY = "cliente.actualizado";

    @Bean
    DirectExchange clienteExchange() {
        return new DirectExchange(EXCHANGE, true, false);
    }

    @Bean
     Queue clienteQueue() {
        return QueueBuilder.durable(QUEUE).build();
    }

    @Bean
    Binding clienteBinding() {
        return BindingBuilder
                .bind(clienteQueue())
                .to(clienteExchange())
                .with(ROUTING_KEY);
    }

    @Bean
    JacksonJsonMessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}