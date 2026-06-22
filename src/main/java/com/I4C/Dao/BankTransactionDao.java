package com.I4C.Dao;

import java.util.List;

import com.I4C.Dto.BankTransaction;

public interface BankTransactionDao {
    void insertTransaction(BankTransaction entity, int bankCode);
    List<BankTransaction> getBankTransactionData(String AckNo,String jobId);
    void insertExceptionTransaction(List<BankTransaction> ExceptionRecords,int bankCode );
    void saveErrorTransaction(BankTransaction txn,int bankCode );
//    void updateHoldFlagToProcessed(String acknowledgementNo, int bankCode);
     int areAllProcessed(String ackNo,int bankcode);
}