package com.activemq.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrintRequestDto {
    private String uuidDevice;
    private Integer customerId;
    private Integer numberOfCards;
}
