package com.I4C.Dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class MergedTransaction {
    private String type;          // UPI, IMPS, NEFT, RTGS, ATM, OTHER
    private String rrn;           // RRN or UTR
    private String postDate;
    private String valueDate;
    private List<String> descriptions = new ArrayList<>();
    private String withdrawal;
    private String deposit;
    private String balance;
    private String ifscCode;
    private Boolean IsDebit;
    private LocalDate transactionDate;
    private String atmTime;
    private String atmTerminalNo;
    private String payeeVpa;
    @Override
    public String toString() {
        String rrnLabel;
        if ("NEFT".equalsIgnoreCase(type) || "RTGS".equalsIgnoreCase(type)) {
            rrnLabel = type + " UTR: " + (rrn != null ? rrn : "N/A");
        } else if ("ATM".equalsIgnoreCase(type)) {
            rrnLabel = type + " Ref: " + (rrn != null ? rrn : "N/A");
        } else {
            rrnLabel = type + " RRN: " + (rrn != null ? rrn : "N/A");
        }

        return rrnLabel +
               "\n  Postdate: " + (postDate != null ? postDate : "N/A") +
               ", Valuedate: " + (valueDate != null ? valueDate : "N/A") +
               "\n  Descriptions: " + String.join(" | ", descriptions) +
               "\n  Wdl: " + (withdrawal != null ? withdrawal : "N/A") +
               ", Dep: " + (deposit != null ? deposit : "N/A") +
               ", Bal: " + (balance != null ? balance : "N/A") + "\n";
    }

}
