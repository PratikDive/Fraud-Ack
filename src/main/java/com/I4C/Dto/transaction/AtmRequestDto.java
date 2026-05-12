package com.I4C.Dto.transaction;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AtmRequestDto {

    private String date;
    private String time;
    private String rrn;
    private String channel;
    private String terminalNumber;
    private String txnAmount;

}
