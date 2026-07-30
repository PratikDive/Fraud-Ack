package com.I4C.Dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ParsedNarration {

    private String type;       // UPI / ATM / IMPS / NEFT / RTGS / CHQ
    private String rrn;        // transaction reference / RRN

    // ATM specific
    private String atmTime;          // "18:19" — extracted from narration
    private String atmTerminalNo;    // "MCRM87" — after RRN in narration

    // UPI specific
    private String payeeVpa;         // "paytm.s25ipro@pty" — after RRN in narration
}