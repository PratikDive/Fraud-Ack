package com.I4C.Dto;


import lombok.Builder;
import lombok.Data;

@Data
public class ImpsApiResponseDto {

    private String status;
    private String code;
    private String message;
    private ImpsData data;

    @Data
    public static class ImpsData{

        private String tenant;
        private String beneAccountNumber;
        private String txnDate;
        private String txnTime;
        private String beneficiaryBankIfsc;
        private String remitterMobileNo;
        private String rrn;


    }
}
