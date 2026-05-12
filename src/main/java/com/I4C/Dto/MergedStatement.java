package com.I4C.Dto;

import java.util.List;

import lombok.Data;

@Data
public class MergedStatement {
    private String ifscCode;
    private List<MergedTransaction> transactions;

    // getters and setters
}