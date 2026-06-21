package com.mental.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // ==================== 预约通知 ====================

    public static final String QUEUE_APPOINTMENT_NOTIFY = "appointment.notify.queue";
    public static final String EXCHANGE_APPOINTMENT = "appointment.exchange";
    public static final String ROUTING_APPOINTMENT_SUCCESS = "appointment.success";

    // ==================== 帖子计数异步更新 ====================

    public static final String QUEUE_POST_COUNT_UPDATE = "post.count.update.queue";
    public static final String EXCHANGE_POST = "post.exchange";
    public static final String ROUTING_POST_COUNT_UPDATE = "post.count.update";

    // ==================== 预约 Exchange / Queue / Binding ====================

    @Bean
    public DirectExchange appointmentExchange() {
        return new DirectExchange(EXCHANGE_APPOINTMENT, true, false);
    }

    @Bean
    public Queue appointmentNotifyQueue() {
        return new Queue(QUEUE_APPOINTMENT_NOTIFY, true);
    }

    @Bean
    public Binding appointmentNotifyBinding(Queue appointmentNotifyQueue, DirectExchange appointmentExchange) {
        return BindingBuilder.bind(appointmentNotifyQueue)
                .to(appointmentExchange)
                .with(ROUTING_APPOINTMENT_SUCCESS);
    }

    // ==================== 帖子计数 Exchange / Queue / Binding ====================

    @Bean
    public DirectExchange postExchange() {
        return new DirectExchange(EXCHANGE_POST, true, false);
    }

    @Bean
    public Queue postCountUpdateQueue() {
        return new Queue(QUEUE_POST_COUNT_UPDATE, true);
    }

    @Bean
    public Binding postCountUpdateBinding(Queue postCountUpdateQueue, DirectExchange postExchange) {
        return BindingBuilder.bind(postCountUpdateQueue)
                .to(postExchange)
                .with(ROUTING_POST_COUNT_UPDATE);
    }

    @Bean
    public MessageConverter rabbitJsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
