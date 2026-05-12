package com.I4C.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OkMessage {
    @JsonProperty("RcptData")
    private String rcptData;

    @JsonProperty("CustNum")
    private String custNum;

    @JsonProperty("AcctNum")
    private String acctNum;
}
