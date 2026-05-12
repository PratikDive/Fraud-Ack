package com.I4C.utils;

import lombok.Getter;

@Getter
public enum ProcessStatus {

    PROCESSED("PROCESSED"),
    UNPROCESSED("UNPROCESSED"),
    PENDING("PENDING");

    private final String code;

    ProcessStatus(String code) {
        this.code = code;
    }

}


