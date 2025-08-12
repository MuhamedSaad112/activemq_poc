package com.activemq.controller;

import com.activemq.dto.PrintRequestDto;
import com.activemq.entity.PrintJob;
import com.activemq.repository.PrintJobRepository;
import com.activemq.service.PrintService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/print")
@AllArgsConstructor
public class PrintController {

    private final PrintJobRepository repo;
    private final PrintService printService;

    @PostMapping
    public ResponseEntity<?> submitPrint(@RequestBody PrintRequestDto dto) {
        UUID jobId = printService.submitPrintRequest(dto);
        return ResponseEntity.ok("Request received with Job ID: " + jobId);
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<?> status(@PathVariable UUID jobId) {
        PrintJob job = repo.findById(jobId).orElse(null);
        return ResponseEntity.ok(job == null ? "NOT_FOUND" : job.getStatus());
    }
}
