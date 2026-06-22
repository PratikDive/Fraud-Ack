package com.I4C.Dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class RtgsIfscRequestDto {

    @JsonProperty("DfltStr1")
    private String DfltStr1 = "E";

    @JsonProperty("IFSCCode")
    private String IfscCode;

    @JsonProperty("DfltStr3")
    private String DfltStr3 = "NE";

    @JsonProperty("BankCode")
    private String BankCode = "";

    @JsonProperty("BankName")
    private String BankName = "";

    @JsonProperty("BrchCode")
    private int BrchCode = 0;

    @JsonProperty("BrchName")
    private String BrchName = "";

    @JsonProperty("Dt1")
    private String Dt1 = "00000000";

    @JsonProperty("DfltStr8")
    private String DfltStr8 = "";

    @JsonProperty("DfltStr9")
    private String DfltStr9 = "";

    @JsonProperty("DfltStr10")
    private String DfltStr10 = "";

    @JsonProperty("DfltStr11")
    private String DfltStr11 = "";

    @JsonProperty("DfltStr12")
    private String DfltStr12 = "";

    @JsonProperty("DfltStr13")
    private String DfltStr13 = "";

    @JsonProperty("DfltStr14")
    private String DfltStr14 = "";

    @JsonProperty("DfltStr15")
    private String DfltStr15 = "";

}
