package com.activemq.event;

import com.activemq.entity.PrintJob;
import com.activemq.repository.PrintJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class PrintEventListener {

    private final PrintJobRepository repo;

    @EventListener
    public void handlePrintSuccess(PrintSuccessEvent event) {
        PrintJob job = event.getPrintJob();
        log.info("Print Success Event for Job: {}", job.getJobId());
        job.setUpdatedAt(LocalDateTime.now());
        repo.save(job);
    }
}
