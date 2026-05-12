package com.I4C.Dto.transaction;

import lombok.Data;

@Data
public class AcknowledgementDto {
private String data;
private String message;
private boolean status;
}
