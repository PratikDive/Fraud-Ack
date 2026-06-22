package com.I4C.Dto;

import java.util.List;

import lombok.Data;

@Data
public class DisputeResponseDTO {
    private String acknowledgementNo;
    private String jobId;
    private List<Object> transactions; // can hold HoldTransactionDTO and MoneyTransferDTO
    private String transactionDate;

    // Getters/Setters
}
