package com.I4C.Dto;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UpiRequestDto {

    private String rrn;
    private String txnDate;
    private String date;
    private String amount;
    private String payeeVpa;


}
