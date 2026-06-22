package com.I4C.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.I4C.Dao.BankTransactionDao;
import com.I4C.Dto.BankTransaction;
import com.I4C.Dto.DisputeErrorResponseDTO;

import com.I4C.Dto.DisputeResponseDTO;
import com.I4C.Dto.ErrorTransactionDTO;
import com.I4C.Dto.HoldTransactionDTO;
import com.I4C.Dto.MoneyTransferDTO;

@Service
public class BankTransactionService {

    @Autowired
    private BankTransactionDao bankTransactionDao;

    @Autowired
    private ModelMapper modelMapper;

    public void saveDisputeResponse(DisputeResponseDTO disputeResponse, int BankCode) {
        for (Object txnObj : disputeResponse.getTransactions()) {
            BankTransaction entity = modelMapper.map(txnObj, BankTransaction.class);

            // Common fields from DisputeResponseDTO
            entity.setAcknowledgementNo(disputeResponse.getAcknowledgementNo());
            entity.setJobId(disputeResponse.getJobId());
//            if(disputeResponse.getTransactionDate() != null) {
//                entity.setTransactionDatetime(LocalDate.parse(disputeResponse.getTransactionDate()));
//            }

            bankTransactionDao.insertTransaction(entity, BankCode);
        }
    }
    
    
    public void saveErrorResponse(DisputeErrorResponseDTO errorResponse, int bankCode) {
        for (ErrorTransactionDTO txnDto : errorResponse.getTransactions()) {
            BankTransaction entity = modelMapper.map(txnDto, BankTransaction.class);
            entity.setAcknowledgementNo(errorResponse.getAcknowledgementNo());
            entity.setJobId(errorResponse.getJobId());
            bankTransactionDao.saveErrorTransaction(entity, bankCode);
        }
    }
    
    
    public void fetchBankTransactionData(String ackNo,String jobId) {
    	bankTransactionDao.getBankTransactionData( ackNo, jobId);
    }   
}