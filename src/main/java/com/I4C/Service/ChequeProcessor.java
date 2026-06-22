package com.I4C.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import com.I4C.Dao.TransactionProcessor;
import com.I4C.Dto.CHQTransactionDTO;
import com.I4C.Dto.CbsChequeBeneficiaryDto;
import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Dto.TransactionDTO;
import com.I4C.Repository.CbsRepository;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ChequeProcessor implements TransactionProcessor<CHQTransactionDTO> {

    private final CbsRepository cbsRepository;

    public ChequeProcessor(CbsRepository cbsRepository) {
        this.cbsRepository = cbsRepository;
    }

    @Override
    public CHQTransactionDTO process(String token, DisputeRequestDTO request, TransactionDTO txnObj) {

        CHQTransactionDTO chqTxn = new CHQTransactionDTO();

        String chqNo = txnObj.getRrn();   // CHQ_NO was stored here during merge

        Optional<CbsChequeBeneficiaryDto> beneficiaryOpt =
                cbsRepository.getChequeBeneficiaryDetails(chqNo);

        if (beneficiaryOpt.isPresent()) {
            CbsChequeBeneficiaryDto beneficiary = beneficiaryOpt.get();

            chqTxn.setChequeNo(beneficiary.getChqNo());
            chqTxn.setIfscCode(beneficiary.getIfscCode());

            // No real "manager" concept in CBS — teller substituted
            chqTxn.setManagerName(
                    beneficiary.getTellerName() != null ? beneficiary.getTellerName() : "NA");

            // No mobile number column available for teller — hardcoded
            chqTxn.setManagerNumber("9999999999");

            // Branch name used as withdrawal location
            chqTxn.setWithdrawalLocation(
                    beneficiary.getBrName() != null ? beneficiary.getBrName() : "NA");

            // No payee account number column in this query — hardcoded
            chqTxn.setPayeeAccountNumber("NA");

            if (beneficiary.getJournalDate() != null) {
                chqTxn.setWithdrawalDate(
                        LocalDateTime.parse(beneficiary.getJournalDate().atStartOfDay()
                                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
            }

            log.info("Cheque beneficiary found CHQ_NO:{} payeeName:{} branch:{}",
                    chqNo, beneficiary.getPayeeName(), beneficiary.getBrName());

        } else {
            log.warn("No beneficiary details found for CHQ_NO: {} — using fallback values", chqNo);

            chqTxn.setChequeNo(chqNo);
            chqTxn.setIfscCode(request.getIfscCode());
            chqTxn.setManagerNumber("NA");
            chqTxn.setManagerNumber("9999999999");
            chqTxn.setWithdrawalLocation("NA");
            chqTxn.setPayeeAccountNumber("NA");
            chqTxn.setWithdrawalDate(
                    LocalDateTime.parse(txnObj.getTransactionDate() != null
                            ? txnObj.getTransactionDate()
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                            : "NA"));
        }

        // ── Common fields — same pattern as other processors ────────────────
        chqTxn.setAmount(txnObj.getAmount());
        chqTxn.setDisputedAmount(request.getDisputeAmount());
        chqTxn.setRootAccountNumber(request.getAccountNumber());
        chqTxn.setRootRrnTransactionId(request.getRrnTransactionId());
        chqTxn.setRootBankId(36);
        chqTxn.setRemarks("xyz");
        chqTxn.setRootEffectiveBalance(request.getBalance());
        chqTxn.setRootIfscCode(request.getIfscCode());
        chqTxn.setPhoneNumber("7973748131");
        chqTxn.setEmail("NA");
        chqTxn.setPanNumber("ADDPE4220C");
        chqTxn.setTxnType("CHQ");

        return chqTxn;
    }
}