package com.I4C.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class AccountValidationResDto {
	  @JsonProperty("AccntNum1")
	    private String accntNum1;

	    @JsonProperty("DfltStr91")
	    private String dfltStr91;

	    @JsonProperty("DfltStr92")
	    private String dfltStr92;

	    @JsonProperty("CustNum91")
	    private String custNum91;

	    @JsonProperty("DfltStr93")
	    private String dfltStr93;

	    @JsonProperty("DfltStr94")
	    private String dfltStr94;

	    @JsonProperty("DfltStr95")
	    private String dfltStr95;

	    @JsonProperty("DfltStr96")
	    private String dfltStr96;

	    @JsonProperty("DfltStr97")
	    private String dfltStr97;

	    @JsonProperty("Amt91")
	    private String amt91;

	    @JsonProperty("Amt92")
	    private String amt92;

	    @JsonProperty("Dt91")
	    private String dt91;

	    @JsonProperty("DfltStr98")
	    private String dfltStr98;

	    @JsonProperty("DfltStr99")
	    private String dfltStr99;

	    @JsonProperty("DefInt101")
	    private Integer defInt101;

	    @JsonProperty("VisheshFlag")
	    private String visheshFlag;

	    @JsonProperty("VIPCODE")
	    private String vipcode;

	    @JsonProperty("AcctDesc")
	    private String acctDesc;

	    @JsonProperty("Pan")
	    private String pan;

	    @JsonProperty("AadharNum")
	    private String aadharNum;

	    @JsonProperty("MobileNum")
	    private String mobileNum;

	    @JsonProperty("ATMFlag")
	    private String atmFlag;

	    @JsonProperty("CHQFlag")
	    private String chqFlag;}
