package com.I4C.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class SetHoldResponse {

    @JsonProperty("status")
    private String status;

    @JsonProperty("message")
    private String message;

    @JsonProperty("response")
    private ResponseData response;

    @JsonProperty("error")
    private int error;


    // Inner class for "response" object
    @Data
    public static class ResponseData {

        @JsonProperty("RcptData")
        private String rcptData;

        @JsonProperty("CustNum")
        private String custNum;

    }
}
