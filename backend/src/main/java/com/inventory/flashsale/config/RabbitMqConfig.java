package com.inventory.flashsale.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
@ConditionalOnProperty(prefix = "app.features", name = "rabbitmq-enabled", havingValue = "true", matchIfMissing = true)
public class RabbitMqConfig {

    @Bean
    public TopicExchange orderExchange(AppRabbitProperties properties) {
        return new TopicExchange(properties.getExchange().getOrder(), true, false);
    }

    @Bean
    public Queue orderCreateQueue(AppRabbitProperties properties) {
        return QueueBuilder.durable(properties.getQueue().getOrderCreate())
            .deadLetterExchange(properties.getExchange().getOrder())
            .deadLetterRoutingKey(properties.getRoutingKey().getOrderDead())
            .build();
    }

    @Bean
    public Queue orderNotifyQueue(AppRabbitProperties properties) {
        return QueueBuilder.durable(properties.getQueue().getOrderNotify())
            .deadLetterExchange(properties.getExchange().getOrder())
            .deadLetterRoutingKey(properties.getRoutingKey().getOrderDead())
            .build();
    }

    @Bean
    public Queue orderDeadQueue(AppRabbitProperties properties) {
        return QueueBuilder.durable(properties.getQueue().getOrderDead()).build();
    }

    @Bean
    public Binding orderCreateBinding(Queue orderCreateQueue, TopicExchange orderExchange, AppRabbitProperties properties) {
        return BindingBuilder.bind(orderCreateQueue)
            .to(orderExchange)
            .with(properties.getRoutingKey().getOrderCreate());
    }

    @Bean
    public Binding orderNotifyBinding(Queue orderNotifyQueue, TopicExchange orderExchange, AppRabbitProperties properties) {
        return BindingBuilder.bind(orderNotifyQueue)
            .to(orderExchange)
            .with(properties.getRoutingKey().getOrderNotify());
    }

    @Bean
    public Binding orderDeadBinding(Queue orderDeadQueue, TopicExchange orderExchange, AppRabbitProperties properties) {
        return BindingBuilder.bind(orderDeadQueue)
            .to(orderExchange)
            .with(properties.getRoutingKey().getOrderDead());
    }

    @Bean
    public JacksonJsonMessageConverter jacksonJsonMessageConverter(JsonMapper jsonMapper) {
        return new JacksonJsonMessageConverter(jsonMapper);
    }
}
