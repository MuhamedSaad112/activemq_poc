package com.activemq.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "print_job", indexes = {
        @Index(name = "idx_job_id", columnList = "jobId")
})
public class PrintJob {
    @Id
    private UUID jobId;

    private String uuidDevice;
    private Integer customerId;
    private Integer numberOfCards;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
