package com.I4C.Dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewPrintStatementData {
    @JsonProperty("Coll")
    private List<Coll> coll;

    @JsonProperty("OkMessage")
    private OkMessage okMessage;
}
