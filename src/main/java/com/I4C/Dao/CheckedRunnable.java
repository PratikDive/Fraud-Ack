package com.I4C.Dao;

@FunctionalInterface
public interface CheckedRunnable {
    void run() throws Exception;
}

