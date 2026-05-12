package com.I4C.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RsHeader {
    @JsonProperty("MsgLen")
    private String msgLen;

    @JsonProperty("MsgTyp")
    private String msgTyp;

    @JsonProperty("CycNum")
    private String cycNum;

    @JsonProperty("MsgNum")
    private String msgNum;

    @JsonProperty("SegNum")
    private String segNum;

    @JsonProperty("FrntEndNum")
    private String frntEndNum;

    @JsonProperty("TermNum")
    private String termNum;

    @JsonProperty("InstNum")
    private int instNum;

    @JsonProperty("BrchNum")
    private int brchNum;

    @JsonProperty("WorkstationNum")
    private String workstationNum;

    @JsonProperty("TellerNum")
    private String tellerNum;

    @JsonProperty("TrnNum")
    private String trnNum;

    @JsonProperty("JrnlNum")
    private int jrnlNum;

    @JsonProperty("RsHdrDt")
    private String rsHdrDt;

    @JsonProperty("Flag1")
    private String flag1;

    @JsonProperty("Flag2")
    private String flag2;

    @JsonProperty("Flag3")
    private String flag3;

    @JsonProperty("Flag4")
    private String flag4;

    @JsonProperty("Flag5")
    private String flag5;

    @JsonProperty("OutputType")
    private String outputType;
}
