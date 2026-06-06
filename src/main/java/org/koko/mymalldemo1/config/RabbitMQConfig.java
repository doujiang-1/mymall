package org.koko.mymalldemo1.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    /** 订单普通交换机 */
    public static final String ORDER_EXCHANGE = "order.exchange";

    /** 订单延时队列（消息TTL=30分钟） */
    public static final String ORDER_DELAY_QUEUE = "order.delay.queue";

    /** 订单死信交换机 */
    public static final String ORDER_DLX_EXCHANGE = "order.dlx.exchange";

    /** 订单死信队列（真正处理超时的队列） */
    public static final String ORDER_DLX_QUEUE = "order.dlx.queue";

    /** 延时队列的路由key */
    public static final String ORDER_DELAY_KEY = "order.create";

    /** 死信队列的路由key */
    public static final String ORDER_DLX_KEY = "order.cancel";

    /** 普通交换机 */
    @Bean
    public DirectExchange orderExchange() {
        return new DirectExchange(ORDER_EXCHANGE);
    }

    /** 死信交换机 */
    @Bean
    public DirectExchange orderDlxExchange() {
        return new DirectExchange(ORDER_DLX_EXCHANGE);
    }

    /** 延时队列：30分钟TTL，消息超时后进入死信交换机 */
    @Bean
    public Queue orderDelayQueue() {
        return QueueBuilder.durable(ORDER_DELAY_QUEUE)
                .ttl(30000)  // 30分钟 = 1800000ms
                .deadLetterExchange(ORDER_DLX_EXCHANGE)
                .deadLetterRoutingKey(ORDER_DLX_KEY)
                .build();
    }

    /** 死信队列：真正处理超时订单 */
    @Bean
    public Queue orderDlxQueue() {
        return QueueBuilder.durable(ORDER_DLX_QUEUE).build();
    }

    /** 绑定：普通交换机 → 延时队列 */
    @Bean
    public Binding orderDelayBinding() {
        return BindingBuilder
                .bind(orderDelayQueue())
                .to(orderExchange())
                .with(ORDER_DELAY_KEY);
    }

    /** 绑定：死信交换机 → 死信队列 */
    @Bean
    public Binding orderDlxBinding() {
        return BindingBuilder
                .bind(orderDlxQueue())
                .to(orderDlxExchange())
                .with(ORDER_DLX_KEY);
    }

    /** RabbitTemplate（消息发送模板） */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(new Jackson2JsonMessageConverter());
        return template;
    }
}