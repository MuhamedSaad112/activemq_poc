package com.activemq.service;

import com.activemq.dto.PrintRequestDto;
import com.activemq.entity.PrintJob;
import com.activemq.event.PrintJobCreatedEvent;
import com.activemq.repository.PrintJobRepository;
import lombok.AllArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@AllArgsConstructor
public class PrintService {

    private final JmsTemplate jmsTemplate;
    private final PrintJobRepository printJobRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Transactional
    public UUID submitPrintRequest(PrintRequestDto dto) {
        UUID jobId = UUID.randomUUID();

        PrintJob job = new PrintJob();
        job.setJobId(jobId);
        job.setUuidDevice(dto.getUuidDevice());
        job.setCustomerId(dto.getCustomerId());
        job.setNumberOfCards(dto.getNumberOfCards());
        job.setStatus("PENDING");
        job.setCreatedAt(LocalDateTime.now());
        job.setUpdatedAt(LocalDateTime.now());
        printJobRepository.save(job);
        applicationEventPublisher.publishEvent(new PrintJobCreatedEvent(this, job));
        return jobId;
    }
}
