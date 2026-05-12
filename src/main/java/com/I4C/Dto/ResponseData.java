package com.I4C.Dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResponseData {
    @JsonProperty("RsHeader")
    private RsHeader rsHeader;

    @JsonProperty("NewPrintStatementData")
    private List<NewPrintStatementData> newPrintStatementData;
}