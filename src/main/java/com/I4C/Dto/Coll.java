package com.I4C.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Coll {
    @JsonProperty("HeaderIndicator1")
    private String headerIndicator1;

    // Account details (HeaderIndicator1 = "00")
    @JsonProperty("AccntNum1")
    private String accntNum1;

    @JsonProperty("AcctCurr")
    private String acctCurr;

    @JsonProperty("AcctTyp")
    private String acctTyp;

    @JsonProperty("PgNum")
    private String pgNum;

    @JsonProperty("InstNum")
    private Integer instNum;

    @JsonProperty("InstName")
    private String instName;

    @JsonProperty("BrCode")
    private String brCode;

    @JsonProperty("BrName")
    private String brName;

    @JsonProperty("BrAdd1")
    private String brAdd1;

    @JsonProperty("BrAdd2")
    private String brAdd2;

    @JsonProperty("BrAdd3")
    private String brAdd3;

    @JsonProperty("BrPostcode")
    private String brPostcode;

    @JsonProperty("Brphone")
    private Long brphone;

    @JsonProperty("BrEmail")
    private String brEmail;

    @JsonProperty("Name")
    private String name;

    @JsonProperty("Addr1")
    private String addr1;

    @JsonProperty("Addr2")
    private String addr2;

    @JsonProperty("Addr3")
    private String addr3;

    @JsonProperty("Addr4")
    private String addr4;

    @JsonProperty("Postcode")
    private String postcode;

    @JsonProperty("Email")
    private String email;

    @JsonProperty("ClrdBal")
    private String clrdBal;

    @JsonProperty("UnclBal")
    private String unclBal;

    @JsonProperty("Lmt")
    private String lmt;

    @JsonProperty("DrawingAmt")
    private String drawingAmt;

    @JsonProperty("TomRate")
    private String tomRate;

    @JsonProperty("StmtDt")
    private String stmtDt;

    @JsonProperty("StmtTime")
    private String stmtTime;

    @JsonProperty("StrtDt")
    private String strtDt;

    @JsonProperty("EndDt")
    private String endDt;

    @JsonProperty("ModBal")
    private String modBal;

    @JsonProperty("JointName1")
    private String jointName1;

    @JsonProperty("JointName2")
    private String jointName2;

    @JsonProperty("JointName3")
    private String jointName3;

    @JsonProperty("IfscCode")
    private String ifscCode;

    @JsonProperty("MicrCode")
    private String micrCode;

    @JsonProperty("LimStDt")
    private String limStDt;

    @JsonProperty("LimExpDt")
    private String limExpDt;

    @JsonProperty("TtlAccr")
    private String ttlAccr;

    @JsonProperty("AcctShrtName")
    private String acctShrtName;

    @JsonProperty("CkycNum")
    private String ckycNum;

    // Brought Forward (HeaderIndicator1 = "98")
    @JsonProperty("BFTxt")
    private String bfTxt;

    @JsonProperty("BFBal")
    private String bfBal;

    // Transactions (HeaderIndicator1 = "01")
    @JsonProperty("Postdate")
    private String postdate;

    @JsonProperty("Valuedate")
    private String valuedate;

    @JsonProperty("Stmtdesc")
    private String stmtdesc;

    @JsonProperty("Chqno")
    private String chqno;

    @JsonProperty("Wdl")
    private String wdl;

    @JsonProperty("Dep")
    private String dep;

    @JsonProperty("Bal")
    private String bal;

    // Closing Balance (HeaderIndicator1 = "99")
    @JsonProperty("CFTxt")
    private String cfTxt;

    @JsonProperty("CFBal")
    private String cfBal;

    @JsonProperty("TtlDRCnt")
    private String ttlDRCnt;

    @JsonProperty("TtlCRCnt")
    private String ttlCRCnt;

    @JsonProperty("TtlDR")
    private String ttlDR;

    @JsonProperty("TtlCR")
    private String ttlCR;

    @JsonProperty("Coll2")
    private String coll2;

    @JsonProperty("EndDesc")
    private String endDesc;

    @JsonProperty("EndNote")
    private String endNote;
}
