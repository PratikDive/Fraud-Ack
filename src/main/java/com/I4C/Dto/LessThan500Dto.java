package com.I4C.Dto;


import com.I4C.Dao.BaseTransactionDTO;
import lombok.Data;

@Data
public class LessThan500Dto implements BaseTransactionDTO {

    private Double amount;
    private Double disputedAmount;
    private String txnType ="Others Less than 500";
    private String txnTypeId ="17";
    private String phoneNumber;
    private String email;
    private String panNumber;
    private String rootAccountNumber;
    private String rootRrnTransactionId;
    private Integer rootBankId;
    private String statusCode="00";
    private String remarks;
    private Double rootEffectiveBalance;
    private String rootIfscCode;

}
