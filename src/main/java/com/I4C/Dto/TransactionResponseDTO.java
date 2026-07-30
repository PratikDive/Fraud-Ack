package com.I4C.Dto;

import lombok.Data;

@Data
public class TransactionResponseDTO {

    private String accountNumber;
    private String ifsc;
    private String bank;
    private String atmId;
    private String atmOfBank;
    private String placeOfAtm;
    private String phoneNumber;
    private String email;
    private String remarks;

    private String mid;
    private String tid;
    private String approval_code;
    private String merchant_name;
    private String pos_transaction_id;

}
