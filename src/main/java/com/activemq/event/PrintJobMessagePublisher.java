package com.activemq.event;

import com.activemq.dto.PrintMessage;
import com.activemq.entity.PrintJob;
import jakarta.jms.DeliveryMode;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.activemq.ScheduledMessage;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@AllArgsConstructor
@Slf4j
public class PrintJobMessagePublisher {

    private final JmsTemplate jmsTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPrintJobCreated(PrintJobCreatedEvent event) {
        PrintJob job = event.getJob();

        PrintMessage message = new PrintMessage(
                job.getJobId(),
                job.getUuidDevice(),
                job.getCustomerId(),
                job.getNumberOfCards(),
                5000
        );

        jmsTemplate.convertAndSend("card.print.queue", message, msg -> {
            msg.setLongProperty(ScheduledMessage.AMQ_SCHEDULED_DELAY, message.getDelayMillis());
            msg.setStringProperty("JMSXGroupID", job.getUuidDevice());
            msg.setJMSCorrelationID(job.getJobId().toString());
            msg.setJMSDeliveryMode(DeliveryMode.PERSISTENT);
            msg.setJMSPriority(4);
            return msg;
        });

        log.info("PrintJob message sent to queue after commit. jobId={}", job.getJobId());
    }
}
