package com.activemq.event;


import com.activemq.entity.PrintJob;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class PrintSuccessEvent extends ApplicationEvent {
    private final PrintJob printJob;

    public PrintSuccessEvent(Object source, PrintJob printJob) {
        super(source);
        this.printJob = printJob;
    }
}

