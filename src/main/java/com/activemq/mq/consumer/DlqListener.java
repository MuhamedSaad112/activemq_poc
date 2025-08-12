package com.activemq.mq.consumer;

import com.activemq.dto.PrintMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DlqListener {

    @Autowired
    private JmsTemplate jmsTemplate;

    @JmsListener(destination = "ActiveMQ.DLQ", concurrency = "1-2")
    public void onDeadLetter(PrintMessage message) {
        log.error("Reached DLQ! payload={}", message);
    }
}
