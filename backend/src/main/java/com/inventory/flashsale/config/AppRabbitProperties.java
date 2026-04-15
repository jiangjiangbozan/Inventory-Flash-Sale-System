package com.inventory.flashsale.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component("appRabbitProperties")
@ConfigurationProperties(prefix = "app.rabbitmq")
public class AppRabbitProperties {

    private final Exchange exchange = new Exchange();
    private final Queue queue = new Queue();
    private final RoutingKey routingKey = new RoutingKey();

    public Exchange getExchange() {
        return exchange;
    }

    public Queue getQueue() {
        return queue;
    }

    public RoutingKey getRoutingKey() {
        return routingKey;
    }

    public static class Exchange {
        private String order;

        public String getOrder() {
            return order;
        }

        public void setOrder(String order) {
            this.order = order;
        }
    }

    public static class Queue {
        private String orderCreate;
        private String orderNotify;
        private String orderDead;

        public String getOrderCreate() {
            return orderCreate;
        }

        public void setOrderCreate(String orderCreate) {
            this.orderCreate = orderCreate;
        }

        public String getOrderNotify() {
            return orderNotify;
        }

        public void setOrderNotify(String orderNotify) {
            this.orderNotify = orderNotify;
        }

        public String getOrderDead() {
            return orderDead;
        }

        public void setOrderDead(String orderDead) {
            this.orderDead = orderDead;
        }
    }

    public static class RoutingKey {
        private String orderCreate;
        private String orderNotify;
        private String orderDead;

        public String getOrderCreate() {
            return orderCreate;
        }

        public void setOrderCreate(String orderCreate) {
            this.orderCreate = orderCreate;
        }

        public String getOrderNotify() {
            return orderNotify;
        }

        public void setOrderNotify(String orderNotify) {
            this.orderNotify = orderNotify;
        }

        public String getOrderDead() {
            return orderDead;
        }

        public void setOrderDead(String orderDead) {
            this.orderDead = orderDead;
        }
    }
}
