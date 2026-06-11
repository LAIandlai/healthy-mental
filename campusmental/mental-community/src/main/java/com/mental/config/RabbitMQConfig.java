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

    public static final String QUEUE_APPOINTMENT_NOTIFY = "appointment.notify.queue";

    public static final String EXCHANGE_APPOINTMENT = "appointment.exchange";

    public static final String ROUTING_APPOINTMENT_SUCCESS = "appointment.success";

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

    @Bean
    public MessageConverter rabbitJsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
