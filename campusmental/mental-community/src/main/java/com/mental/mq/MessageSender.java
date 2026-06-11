package com.mental.mq;

import com.mental.config.RabbitMQConfig;
import com.mental.dto.AppointmentNotifyDTO;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class MessageSender {

    private final RabbitTemplate rabbitTemplate;

    public MessageSender(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendAppointmentSuccess(AppointmentNotifyDTO dto) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_APPOINTMENT,
                RabbitMQConfig.ROUTING_APPOINTMENT_SUCCESS,
                dto);
    }
}
