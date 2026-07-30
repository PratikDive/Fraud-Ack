package com.I4C.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class NeftIfscResponseDto {

    @JsonProperty("status")
    private String status;

    @JsonProperty("message")
    private String message;

    @JsonProperty("error")
    private int error;

    private Response response;

    @Data
    public static class Response {

        @JsonProperty("DfltStr1")
        private String DfltStr1;

        @JsonProperty("IfscCode")
        private String IfscCode;

        @JsonProperty("DfltStr3")
        private String DfltStr3;

        @JsonProperty("BankCode")
        private String BankCode;

        @JsonProperty("BankName")
        private String BankName;

        @JsonProperty("BrchCode")
        private int BrchCode;

        @JsonProperty("BrchName")
        private String BrchName;

        @JsonProperty("Dt1")
        private String Dt1;

        @JsonProperty("DfltStr8")
        private String DfltStr8;

        @JsonProperty("DfltStr9")
        private String DfltStr9;

        @JsonProperty("DfltStr10")
        private String DfltStr10;

        @JsonProperty("DfltStr11")
        private String DfltStr11;

        @JsonProperty("DfltStr12")
        private String DfltStr12;

        @JsonProperty("DfltStr13")
        private String DfltStr13;

        @JsonProperty("DfltStr14")
        private String DfltStr14;

        @JsonProperty("DfltStr15")
        private String DfltStr15;


    }


}
