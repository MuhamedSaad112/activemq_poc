package com.activemq.mq.consumer;

import com.activemq.dto.PrintMessage;
import com.activemq.entity.PrintJob;
import com.activemq.event.PrintSuccessEvent;
import com.activemq.exception.NonRetryableException;
import com.activemq.exception.RetryableException;
import com.activemq.repository.PrintJobRepository;
import lombok.AllArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@AllArgsConstructor
@lombok.extern.slf4j.Slf4j
public class PrintCardConsumer {

    private final PrintJobRepository repo;
    private final ApplicationEventPublisher events;

    @Transactional
    @JmsListener(destination = "card.print.queue", concurrency = "5-10", containerFactory = "jmsListenerContainerFactory")
    public void consume(PrintMessage msg, jakarta.jms.Message jmsMsg) {
        int attempt = 1;
        try {
            attempt = jmsMsg.getIntProperty("JMSXDeliveryCount");
        } catch (Exception ignored) {
        }

        Optional<PrintJob> jobOptional = repo.findById(msg.getJobId());
        if (jobOptional.isEmpty()) {
            log.warn("Job not found for jobId={}. Acknowledging message without processing.", msg.getJobId());
            return;
        }

        PrintJob job = jobOptional.get();


        if ("SUCCESS".equalsIgnoreCase(job.getStatus())) {
            log.info("jobId={} already SUCCESS. skipping. attempt={}", job.getJobId(), attempt);
            return;
        }

        log.info("processing jobId={} attempt={}", job.getJobId(), attempt);

        try {
            process(job, msg);
            job.setStatus("SUCCESS");
            job.setUpdatedAt(LocalDateTime.now());
            repo.save(job);
            events.publishEvent(new PrintSuccessEvent(this, job));
        } catch (NonRetryableException nre) {
            job.setStatus("FAILED");
            job.setUpdatedAt(LocalDateTime.now());
            repo.save(job);
            log.warn("non-retryable failure jobId={} → mark FAILED (no redelivery)", job.getJobId());
        } catch (RetryableException re) {
            log.error("retryable failure jobId={} attempt={} → will redeliver", job.getJobId(), attempt, re);
            throw re;
        } catch (Exception ex) {
            log.error("unexpected failure jobId={} attempt={} → will redeliver", job.getJobId(), attempt, ex);
            throw new RetryableException("transient", ex);
        }
    }

    private void process(PrintJob job, PrintMessage msg) {
        //simulate print
        log.info("Simulating print for jobId={} with data={}", job.getJobId(), msg);
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RetryableException("Interrupted during simulated print", e);
        }
    }


}
