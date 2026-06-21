package com.mental.mq;

import com.mental.config.RabbitMQConfig;
import com.mental.dto.AppointmentNotifyDTO;
import com.mental.dto.PostCountUpdateDTO;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class MessageSender {

    private final RabbitTemplate rabbitTemplate;

    public MessageSender(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /** 发送预约成功异步通知 */
    public void sendAppointmentSuccess(AppointmentNotifyDTO dto) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_APPOINTMENT,
                RabbitMQConfig.ROUTING_APPOINTMENT_SUCCESS,
                dto);
    }

    /** 发送帖子计数异步更新消息（点赞/评论） */
    public void sendPostCountUpdate(PostCountUpdateDTO dto) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_POST,
                RabbitMQConfig.ROUTING_POST_COUNT_UPDATE,
                dto);
    }
}
