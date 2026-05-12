package com.I4C.Dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UpiApiRequestDto {

    private String date;
    private String rrn;
    private String amount;
    private String payeeVpa;

}
