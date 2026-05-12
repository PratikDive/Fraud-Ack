package com.I4C.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class RrnSuccessResponseTransactionDto {

	@JsonProperty("RRNUMBER")
	private String rrNumber;
	@JsonProperty("Dt")
	private String dt;
	@JsonProperty("Time")
	private String time;
	@JsonProperty("Inout")
	private String inout;
	@JsonProperty("Stat")
	private String stat;
	@JsonProperty("RRNUMBER1")
	private String rrNumber1;
	@JsonProperty("Dt1")
	private String dt1;
	@JsonProperty("Time1")
	private String time1;
	@JsonProperty("Inout1")
	private String inout1;
	@JsonProperty("Stat1")
	private String stat1;
	@JsonProperty("RRNUMBER2")
	private String rrNumber2;
	@JsonProperty("Dt2")
	private String dt2;
	@JsonProperty("Time2")
	private String time2;
	@JsonProperty("Inout2")
	private String inout2;
	@JsonProperty("Stat2")
	private String stat2;
	@JsonProperty("RRNUMBER3")
	private String rrNumber3;
	@JsonProperty("Dt3")
	private String dt3;
	@JsonProperty("Time3")
	private String time3;
	@JsonProperty("Inout3")
	private String inout3;
	@JsonProperty("Stat3")
	private String stat3;
	@JsonProperty("RRNUMBER4")
	private String rrNumber4;
	@JsonProperty("Dt4")
	private String dt4;
	@JsonProperty("Time4")
	private String time4;
	@JsonProperty("Inout4")
	private String inout4;
	@JsonProperty("Stat4")
	private String stat4;

}
