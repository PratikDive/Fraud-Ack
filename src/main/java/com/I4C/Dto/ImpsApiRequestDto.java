package com.I4C.Dto;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ImpsApiRequestDto {

    private String rrn;
    private String txndate;

}
