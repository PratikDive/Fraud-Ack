package com.I4C.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class SetHoldRequest {

    @JsonProperty("AcctNum1")
    private String acctNum1;

    @JsonProperty("Sign31")
    private String sign31;

    @JsonProperty("DfltStr1")
    private String dfltStr1;

    @JsonProperty("DfltStr2")
    private String dfltStr2;

    @JsonProperty("AcctNum2")
    private String acctNum2;

    @JsonProperty("Dt1")
    private String dt1;

    @JsonProperty("DfltStr3")
    private String dfltStr3;

    @JsonProperty("DfltStr4")
    private String dfltStr4;

    @JsonProperty("Rsn")
    private String rsn;

   }
