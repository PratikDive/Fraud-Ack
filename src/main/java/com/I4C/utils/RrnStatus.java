package com.I4C.utils;

import lombok.Getter;

@Getter
public enum RrnStatus {

  VALID("VALID"),
    INVALID("INVALID");

    private final String code;

    RrnStatus(String code) {
        this.code = code;
    }
}
