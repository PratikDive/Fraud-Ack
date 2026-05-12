package com.I4C.Dto;

import lombok.Data;

import java.util.List;

@Data
public class UpiApiResponse {

    //olive
    private String status;
    private String code;
    private String message;
    private String amount;
    private String payeeVpa;
    private String rrn;
    private UpiData data;


    //MobileWare
    private String errorCode;
    private String errorMsg;
    private List<TransactionDetails> transactionDetails;


    @Data
    public static class UpiData {

        private String creditBank;
        private String creditAccount;
        private String txnDate;
        private String txnTime;
        private String ifsc;
        private String customerId;
        private String txnId;

    }

    @Data
    public static class TransactionDetails {
        private String transactionDate;
        private String transactionTime;
        private String phoneNumber;
        private String payeeBank;
        private String payeeAccountNumber;
        private String ifscCode;
        private String rrn;
        private String transactionId;
        private String status;


    }


}
