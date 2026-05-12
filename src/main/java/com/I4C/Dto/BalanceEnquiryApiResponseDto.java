package com.I4C.Dto;


import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;


@Data
public class BalanceEnquiryApiResponseDto {
	
@JsonProperty("status")
private String status;

@JsonProperty("message")
private String message;

@JsonProperty("response")
private ResponseData response;

@JsonProperty("error")
private int error;


@Data
public class ResponseData {

	@JsonProperty("AcctNum")
	private String acctNum;

	@JsonProperty("DfltStr1")
	private String dfltStr1;

	@JsonProperty("DfltStr2")
	private String dfltStr2;

	@JsonProperty("DfltStr3")
	private String dfltStr3;

	@JsonProperty("DfltStr4")
	private String dfltStr4;

	@JsonProperty("DfltStr5")
	private String dfltStr5;

	@JsonProperty("DfltStr6")
	private String dfltStr6;

	@JsonProperty("DfltStr7")
	private String dfltStr7;

	@JsonProperty("DfltStr8")
	private String dfltStr8;

	@JsonProperty("DfltStr9")
	private String dfltStr9;

	@JsonProperty("DfltStr10")
	private String dfltStr10;

	@JsonProperty("DfltStr11")
	private String dfltStr11;

	@JsonProperty("DfltStr12")
	private String dfltStr12;

	@JsonProperty("DfltStr13")
	private String dfltStr13;

	@JsonProperty("DfltStr14")
	private String dfltStr14;

	@JsonProperty("DfltStr15")
	private String dfltStr15;

	@JsonProperty("DfltStr16")
	private String dfltStr16;

	@JsonProperty("DfltStr17")
	private String dfltStr17;

	@JsonProperty("DfltStr18")
	private String dfltStr18;

	@JsonProperty("DfltStr19")
	private String dfltStr19;

	@JsonProperty("DfltStr20")
	private String dfltStr20;

	@JsonProperty("DfltStr21")
	private String dfltStr21;

	@JsonProperty("DfltStr22")
	private String dfltStr22;

	@JsonProperty("DfltStr23")
	private String dfltStr23;

	@JsonProperty("DfltStr24")
	private String dfltStr24;

	@JsonProperty("DfltStr25")
	private String dfltStr25;

	@JsonProperty("DfltStr26")
	private String dfltStr26;

	@JsonProperty("DfltStr27")
	private String dfltStr27;

	@JsonProperty("DfltStr28")
	private String dfltStr28;

	@JsonProperty("DfltStr29")
	private String dfltStr29;

	@JsonProperty("DfltStr30")
	private String dfltStr30;

	@JsonProperty("DfltStr31")
	private String dfltStr31;

	@JsonProperty("DfltStr32")
	private String dfltStr32;

	@JsonProperty("DfltStr33")
	private String dfltStr33;

	@JsonProperty("DfltStr34")
	private String dfltStr34;

	@JsonProperty("DfltStr35")
	private String dfltStr35;

	@JsonProperty("DfltStr36")
	private String dfltStr36;

	@JsonProperty("DfltStr37")
	private String dfltStr37;

	@JsonProperty("DefInteger1")
	private int defInteger1;

	@JsonProperty("DefInteger2")
	private int defInteger2;

	@JsonProperty("DfltStr38")
	private String dfltStr38;

	@JsonProperty("DfltStr39")
	private String dfltStr39;

	@JsonProperty("DfltStr40")
	private String dfltStr40;

	@JsonProperty("DfltStr41")
	private String dfltStr41;

	@JsonProperty("DfltStr42")
	private String dfltStr42;

	@JsonProperty("DfltStr43")
	private String dfltStr43;

	@JsonProperty("DfltStr44")
	private String dfltStr44;

	@JsonProperty("DfltStr45")
	private String dfltStr45;

	@JsonProperty("DfltStr46")
	private String dfltStr46;

	@JsonProperty("DfltStr47")
	private String dfltStr47;

	@JsonProperty("DfltStr48")
	private String dfltStr48;

	@JsonProperty("DfltStr49")
	private String dfltStr49;

	@JsonProperty("DfltStr50")
	private String dfltStr50;

	@JsonProperty("DfltStr51")
	private String dfltStr51;

	@JsonProperty("DfltStr52")
	private String dfltStr52;

	@JsonProperty("DfltStr53")
	private String dfltStr53;

	@JsonProperty("DfltStr54")
	private String dfltStr54;

	@JsonProperty("DfltStr55")
	private String dfltStr55;

	@JsonProperty("DfltStr56")
	private String dfltStr56;

	@JsonProperty("DfltStr57")
	private String dfltStr57;

	@JsonProperty("DfltStr58")
	private String dfltStr58;

	@JsonProperty("CustNum1")
	private String custNum1;

	@JsonProperty("DefInteger3")
	private String defInteger3;

	@JsonProperty("DefInteger4")
	private String defInteger4;

	@JsonProperty("DefInteger5")
	private String defInteger5;

	@JsonProperty("DefInteger6")
	private String defInteger6;

	@JsonProperty("DefInteger7")
	private int defInteger7;

	@JsonProperty("DefInteger8")
	private String defInteger8;

	@JsonProperty("Ppf_Part_Wdl_Amt")
	private String ppfPartWdlAmt;
}

}
