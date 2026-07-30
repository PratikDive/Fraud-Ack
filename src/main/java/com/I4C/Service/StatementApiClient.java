package com.I4C.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import com.I4C.Dto.BranchCode;
import org.springframework.stereotype.Service;

import com.I4C.Dto.CbsStatementRowDto;
import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Repository.CbsRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class StatementApiClient {

    private final CbsRepository cbsRepository;
    private final BranchCode branchCode;

    // token param removed — CBS DB doesn't need it
    public List<CbsStatementRowDto> fetchStatements(DisputeRequestDTO request) {

        String accountNumber = request.getAccountNumber();


        // Get transaction date from request
        String transactionDate = null;
        if (request.getTransactionDate() != null) {
            transactionDate = String.valueOf(LocalDate.parse(request.getTransactionDate()));
        } else {
            log.warn("No transaction date in request for account: {}", accountNumber);
            return Collections.emptyList();
        }

        log.info("Fetching CBS statement for account: {}, date: {}",
                accountNumber, transactionDate);

        log.info("Branch Code" + branchCode.getBranchCode());
        List<CbsStatementRowDto> rows =
                cbsRepository.getAccountStatement(accountNumber, branchCode.getBranchCode(), LocalDate.parse(transactionDate));

        log.info("CBS statement returned {} rows for account: {}",
                rows.size(), accountNumber);

        return rows;
    }
}