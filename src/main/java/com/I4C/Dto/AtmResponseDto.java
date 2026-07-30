package com.I4C.Dto;


import lombok.Data;

@Data
public class AtmResponseDto {

    private String txnAmount;
    private String transaction_date;
    private String atm_id;
    private String place_of_atm;
    private String remarks;
    private String atm_of_bank;
    private String root_ifsc_code;
    private String phone_number;
    private String email;
    private String pan_number;


    private String mid;
    private String tid;
    private String approval_code;
    private String merchant_name;
    private String pos_transaction_id;


}
