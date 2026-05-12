package com.I4C.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class NeftApiResponse {

    private String status;
    private String message;
    private int error;

    @JsonProperty("response")
    private ResponseData response;

    
    @Data
    public static class ResponseData {
        @JsonProperty("DfltStr3")
        private String dfltStr3; // Payee Account Number

        @JsonProperty("SndIfsc")
        private String sndIfsc;  // IFSC returned by NEFT API

        @JsonProperty("Amt1")
        private String amt1;

        @JsonProperty("Amt2")
        private String amt2;
        
        @JsonProperty("DfltStr13")
        private String dfltStr13; 

        
    }
}
