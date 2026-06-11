package com.mental.mq;

import com.mental.dto.AppointmentNotifyDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 预约成功异步通知：可扩展为邮件、短信等。
 */
@Component
public class AppointmentNotifyListener {

    private static final Logger log = LoggerFactory.getLogger(AppointmentNotifyListener.class);

    @RabbitListener(queues = "appointment.notify.queue")
    public void onAppointmentSuccess(AppointmentNotifyDTO dto) {
        log.info("用户{}预约成功，预约单{}，时段{}（异步通知，可扩展邮件/短信）",
                dto.getUserId(), dto.getAppointmentId(), dto.getSlotTime());
    }
}
