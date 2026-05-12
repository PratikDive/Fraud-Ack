package com.I4C.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class NeftApiRequest {

    @JsonProperty("DfltStr1")
    private String dfltStr1; // <-- UTR goes here

    @JsonProperty("Dt1")
    private String dt1;

    @JsonProperty("Amt1")
    private String amt1;

    @JsonProperty("DfltStr2")
    private String dfltStr2;

    @JsonProperty("DfltStr3")
    private String dfltStr3; // Payee Account Number

    @JsonProperty("DfltStr4")
    private String dfltStr4;

    @JsonProperty("DfltStr5")
    private String dfltStr5;

    @JsonProperty("DfltStr8")
    private String dfltStr8;

    @JsonProperty("DfltStr13")
    private String dfltStr13; // IFSC

    @JsonProperty("Amt2")
    private String amt2;

    @JsonProperty("DfltStr21")
    private String dfltStr21;

    @JsonProperty("ErrCode1")
    private String errCode1; // NEFT-specific

    @JsonProperty("SndIfsc")
    private String sndIfsc;  // NEFT-specific

    // getters/setters
}


    

