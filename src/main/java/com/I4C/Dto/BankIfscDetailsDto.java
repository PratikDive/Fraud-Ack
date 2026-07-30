package com.I4C.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BankIfscDetailsDto {

    private int bankId;
    private String code;
    private String bankName;


}
