package com.activemq.event;

import com.activemq.entity.PrintJob;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class PrintJobCreatedEvent extends ApplicationEvent {
    private final PrintJob job;

    public PrintJobCreatedEvent(Object source, PrintJob job) {
        super(source);
        this.job = job;
    }
}
