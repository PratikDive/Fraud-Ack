package com.I4C.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class StatementRequest {
	
    @JsonProperty("AcctNum1")
    private String AcctNum1;

    @JsonProperty("DfltStr1")
    private String DfltStr1 = "***";

    @JsonProperty("Dt1")
    private String Dt1;

    @JsonProperty("DfltInt1")
    private int DfltInt1 = 0;

    @JsonProperty("DfltStr2")
    private String DfltStr2 = "I";

    @JsonProperty("Dt2")
    private String Dt2;

    @JsonProperty("DfltInt2")
    private int DfltInt2 = 0;

    // getters and setters
}