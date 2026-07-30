package com.I4C.Dto;
import java.time.LocalDateTime;
import java.util.Date;

import lombok.Data;

@Data
public class TransactionDTO {
    private String rrn;
    private double amount;
    private Boolean isDebit;
    private LocalDateTime transactionDate;
    private double balanceAfterTxn;
    private String transactionType;
	private String upiHandle;
    private String transactionTime;
    private double disputeAmount;
    private String terminalNumber;

    // ADD to existing TransactionDTO fields:

    private String atmTime;
    private String atmTerminalNo;
    private String payeeVpa;

}