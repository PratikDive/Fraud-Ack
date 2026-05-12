package com.I4C.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UtrEnquiryRequestDto {

	@JsonProperty("DfltInt1")
	private int dfltInt1;
	@JsonProperty("DfltStr1")
	private String dfltStr1;
	@JsonProperty("Amt1")
	private String amt1;
	@JsonProperty("DfltStr2")
	private String dfltStr2;
	@JsonProperty("DfltStr21")
	private String dfltStr21;
	@JsonProperty("DfltStr22")
	private String dfltStr22;
	@JsonProperty("Dt1")
	private String dt1;
	@JsonProperty("DfltStr23")
	private String dfltStr23;
	@JsonProperty("DfltStr24")
	private String dfltStr24;
	@JsonProperty("DfltStr25")
	private String dfltStr25;
	@JsonProperty("DfltStr26")
	private String dfltStr26;
	@JsonProperty("DfltInt11")
	private int dfltInt11;
	@JsonProperty("LtstKey")
	private String ltstKey;
}
