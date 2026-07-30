package com.I4C.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.I4C.Dto.*;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class StatementMergeService {

//    // ── Entry point: List<DB rows> → MergedStatement ──────────────────────
//    public MergedStatement mergeTransactions(List<CbsStatementRowDto> rows) {
//
//        MergedStatement mergedStatement = new MergedStatement();
//
//        if (rows == null || rows.isEmpty()) {
//            log.warn("No statement rows returned from CBS DB");
//            return mergedStatement;
//        }
//
//        // Set IFSC from first row that has it (all rows for same account share IFSC)
//        rows.stream()
//                .filter(r -> r.getIfscCode() != null && !r.getIfscCode().isBlank())
//                .findFirst()
//                .ifPresent(r -> mergedStatement.setIfscCode(r.getIfscCode()));
//
//        // Group rows by JRNL_NO preserving order (LinkedHashMap)
//        // Same JRNL_NO = same transaction, may have 2-4 rows
//        Map<BigDecimal, List<CbsStatementRowDto>> groupedByJrnl = rows.stream()
//                .collect(Collectors.groupingBy(
//                        CbsStatementRowDto::getJrnlNo,
//                        LinkedHashMap::new,
//                        Collectors.toList()));
//
//        List<MergedTransaction> transactions = new ArrayList<>();
//
//        for (Map.Entry<BigDecimal, List<CbsStatementRowDto>> entry
//                : groupedByJrnl.entrySet()) {
//            log.info("JRNL_NO: {} → {} rows", entry.getKey(), entry.getValue().size());
//            entry.getValue().forEach(r ->
//                    log.info("  tranType={}, amountType={}, narration={}",
//                            r.getTranType(), r.getAmountType(), r.getNarration()));
//            MergedTransaction txn = buildTransaction(entry.getValue());
//            if (txn != null) {
//                transactions.add(txn);
//            }
//        }
//
//        log.info("Merged {} valid transactions from {} JRNL_NO groups",
//                transactions.size(), groupedByJrnl.size());
//
//        mergedStatement.setTransactions(transactions);
//        return mergedStatement;
//    }

    public MergedStatement mergeTransactions(List<CbsStatementRowDto> rows) {

        MergedStatement mergedStatement = new MergedStatement();
        if (rows == null || rows.isEmpty()) return mergedStatement;

        rows.stream()
                .filter(r -> r.getIfscCode() != null && !r.getIfscCode().isBlank())
                .findFirst()
                .ifPresent(r -> mergedStatement.setIfscCode(r.getIfscCode()));

        // ── FIX: sort by JRNL_NO then TRAN_TYPE before grouping ──────────────
        // Ensures each JRNL_NO group has all its rows together
        // TRAN_TYPE=1 first, then TRAN_TYPE=20 within each group
        List<CbsStatementRowDto> sorted = rows.stream()
                .sorted(Comparator.comparing(CbsStatementRowDto::getJrnlNo)
                        .thenComparingInt(CbsStatementRowDto::getTranType))
                .collect(Collectors.toList());

        // Now group — LinkedHashMap preserves JRNL_NO order
        Map<BigDecimal, List<CbsStatementRowDto>> groupedByJrnl = sorted.stream()
                .collect(Collectors.groupingBy(
                        CbsStatementRowDto::getJrnlNo,
                        LinkedHashMap::new,
                        Collectors.toList()));

        // Debug — add temporarily to verify groups
        groupedByJrnl.forEach((jrnlNo, groupRows) -> {
//            log.info("JRNL_NO: {} → {} rows", jrnlNo, groupRows.size());
//            groupRows.forEach(r -> log.info("  tranType={}, narration={}",
//                    r.getTranType(), r.getNarration()));
        });

        List<MergedTransaction> transactions = new ArrayList<>();
        for (Map.Entry<BigDecimal, List<CbsStatementRowDto>> entry
                : groupedByJrnl.entrySet()) {
            MergedTransaction txn = buildTransaction(entry.getValue());
            if (txn != null) transactions.add(txn);
        }

        mergedStatement.setTransactions(transactions);
        return mergedStatement;
    }

    // ── Build one MergedTransaction from a JRNL_NO group ──────────────────
    private MergedTransaction buildTransaction(List<CbsStatementRowDto> group) {

        CbsStatementRowDto financialRow = group.stream()
                .filter(r -> r.getTranType() == 1)
                .findFirst()
                .orElse(null);

        if (financialRow == null) return null;

        ParsedNarration parsed = null;

        // CHQ check on TRAN_TYPE=1 narration (unchanged)
        String financialNarration = financialRow.getNarration();
        if (financialNarration != null &&
                (financialNarration.toUpperCase().contains("CHEQUE")
                        || financialNarration.toUpperCase().contains("CHQ"))) {
            parsed = ParsedNarration.builder()
                    .type("CHQ")
                    .rrn(financialRow.getChqNo())
                    .build();
        } else {
            // Scan TRAN_TYPE=20 rows
            List<CbsStatementRowDto> narrationRows = group.stream()
                    .filter(r -> r.getTranType() == 20)
                    .collect(Collectors.toList());

            for (CbsStatementRowDto row : narrationRows) {
                ParsedNarration p = parseNarration(row.getNarration());
                if (p != null) {
                    parsed = p;
                    break;
                }
            }
        }

        if (parsed == null) return null;

        MergedTransaction txn = new MergedTransaction();
        txn.setType(parsed.getType());
        txn.setRrn(parsed.getRrn());

        // ── NEW: set ATM and UPI extras ────────────────────────────────────
        txn.setAtmTime(parsed.getAtmTime());
        txn.setAtmTerminalNo(parsed.getAtmTerminalNo());
        txn.setPayeeVpa(parsed.getPayeeVpa());

//        if (financialRow.getPostDate() != null)
//            txn.setPostDate(String.valueOf(financialRow.getPostDate()));

        if (financialRow.getPostDate() != null) {
            txn.setTransactionDate(financialRow.getPostDate());
        } else if (financialRow.getTranDate() != null) {
            txn.setTransactionDate(financialRow.getTranDate());
        }

        txn.setIfscCode(financialRow.getIfscCode());

        BigDecimal balance = financialRow.getBalance();
        txn.setBalance(balance != null ? balance.toPlainString() : "0");

        BigDecimal amount  = financialRow.getAmount();
        String amountType  = financialRow.getAmountType();

        if ("DEBIT".equals(amountType)) {
            txn.setWithdrawal(amount != null ? amount.abs().toPlainString() : "0");
            txn.setDeposit("");
            txn.setIsDebit(true);
        } else if ("CREDIT".equals(amountType)) {
            txn.setDeposit(amount != null ? amount.toPlainString() : "0");
            txn.setWithdrawal("");
            txn.setIsDebit(false);
        } else {
            if (amount != null && amount.signum() < 0) {
                txn.setWithdrawal(amount.abs().toPlainString());
                txn.setDeposit("");
                txn.setIsDebit(true);
            } else {
                txn.setDeposit(amount != null ? amount.toPlainString() : "0");
                txn.setWithdrawal("");
                txn.setIsDebit(false);
            }
        }

        return txn;
    }

    // ── Narration parser → returns [type, rrn] or null if not recognized ──
    //
    // Examples:
    // "IMPS/610919024492/GOOGLEINDIADIGI/XXXX4603/IMPS X" → [IMPS, 610919024492]
    // "UPI  588498209124 8140196686-j9ad@ybl"             → [UPI, 588498209124]
    // "RTGS ishmart technogl GSCBH26109910049 IBKL0055"   → [RTGS, GSCBH26109910049]
    // "NEFT GSCB2025011400012 beneficiary name"           → [NEFT, GSCB2025011400012]
    // "BY TRANSFER"                                        → null (skip)
    // "MOB Quick Intra Bill Payment"                       → null (no RRN)

    private ParsedNarration parseNarration(String narration) {
        if (narration == null || narration.isBlank()) return null;

        String trimmed = narration.trim();
        String upper   = trimmed.toUpperCase();

        // ── ATM ────────────────────────────────────────────────────────────────
        // "ATM BHILDI BAN 18:19 610818836666 MCRM87"
        // Extract: RRN (numeric 9-12), time (HH:MM before RRN), terminal (after RRN)
        if (upper.startsWith("ATM") || upper.contains("ATM")) {

            String rrn = extractNumericRrn(trimmed);
            if (rrn != null) {

                // Time: HH:MM pattern anywhere before RRN
                String atmTime = null;
                Pattern timePattern = Pattern.compile("\\b(\\d{1,2}:\\d{2})\\b");
                Matcher timeMatcher = timePattern.matcher(trimmed);
                if (timeMatcher.find()) {
                    atmTime = timeMatcher.group(1);   // "18:19"
                }

                // Terminal: first token AFTER the RRN
                // Split on whitespace, find RRN position, take next token
                String atmTerminal = null;
                String[] tokens = trimmed.split("\\s+");
                for (int i = 0; i < tokens.length - 1; i++) {
                    if (tokens[i].equals(rrn)) {
                        atmTerminal = tokens[i + 1];   // "MCRM87"
                        break;
                    }
                }

                log.debug("ATM parsed → rrn: {}, time: {}, terminal: {}",
                        rrn, atmTime, atmTerminal);

                return ParsedNarration.builder()
                        .type("ATM")
                        .rrn(rrn)
                        .atmTime(atmTime)
                        .atmTerminalNo(atmTerminal)
                        .build();
            }
        }

        // ── UPI ────────────────────────────────────────────────────────────────
        // "UPI 209728103494 paytm.s25ipro@pty"
        // Extract: RRN (12-digit numeric), payeeVpa (token after RRN — contains @)
        if (upper.startsWith("UPI")) {

            String rrn = extractNumericRrn(trimmed);
            if (rrn != null) {

                // PayeeVpa: first token after RRN that contains '@'
                String payeeVpa = null;
                String[] tokens = trimmed.split("\\s+");
                boolean rrnFound = false;
                for (String token : tokens) {
                    if (rrnFound && token.contains("@")) {
                        payeeVpa = token;    // "paytm.s25ipro@pty"
                        break;
                    }
                    if (token.equals(rrn)) {
                        rrnFound = true;
                    }
                }

//                log.debug("UPI parsed → rrn: {}, payeeVpa: {}", rrn, payeeVpa);

                return ParsedNarration.builder()
                        .type("UPI")
                        .rrn(rrn)
                        .payeeVpa(payeeVpa)
                        .build();
            }
        }

        // ── IMPS ───────────────────────────────────────────────────────────────
        // "IMPS/610919024492/GOOGLEINDIADIGI/XXXX4603/IMPS X"
        if (upper.startsWith("IMPS")) {
            Pattern p = Pattern.compile("IMPS[/ ]+(\\d{9,12})");
            Matcher m = p.matcher(upper);
            if (m.find()) {
                return ParsedNarration.builder()
                        .type("IMPS")
                        .rrn(m.group(1))
                        .build();
            }
        }

        // ── RTGS ───────────────────────────────────────────────────────────────
        if (upper.startsWith("RTGS")) {
            String utr = extractAlphanumericUtr(trimmed);
            if (utr != null) {
                return ParsedNarration.builder()
                        .type("RTGS")
                        .rrn(utr)
                        .build();
            }
        }

        // ── NEFT ───────────────────────────────────────────────────────────────
        if (upper.startsWith("NEFT")) {
            String utr = extractAlphanumericUtr(trimmed);
            if (utr == null) utr = extractNumericRrn(trimmed);
            if (utr != null) {
                return ParsedNarration.builder()
                        .type("NEFT")
                        .rrn(utr)
                        .build();
            }
        }

        return null;  // unrecognized narration
    }

    // 9 to 12 digit numeric RRN
    // e.g., "588498209124" from "UPI  588498209124 8140196686-j9ad@ybl"
    private String extractNumericRrn(String narration) {
        Pattern p = Pattern.compile("\\b(\\d{9,12})\\b");
        Matcher m = p.matcher(narration);
        if (m.find()){
//            log.info("UPI trace RRN found in statement " + m);
            return m.group(1);}
        return null;
    }

    // Alphanumeric UTR: 4 uppercase letters + 12 or more alphanumeric chars = 16+ total
    // e.g., "GSCBH26109910049" from RTGS narration
    // Uses narration.toUpperCase() for matching
    private String extractAlphanumericUtr(String narration) {
        Pattern p = Pattern.compile("\\b([A-Z]{4}[A-Z0-9]{12,})\\b");
        Matcher m = p.matcher(narration.toUpperCase());
        if (m.find()) return m.group(1);
        return null;
    }

    // ── convertToTransactionDTOs: MergedTransaction → TransactionDTO ──────
    // Called by DisputeProcessor after merging
    public List<TransactionDTO> convertToTransactionDTOs(List<MergedTransaction> mergedTransactions) {

        List<TransactionDTO> dtos = new ArrayList<>();

        for (MergedTransaction mt : mergedTransactions) {
            TransactionDTO dto = new TransactionDTO();
            dto.setRrn(mt.getRrn());
            dto.setTransactionType(mt.getType());
            dto.setIsDebit(Boolean.TRUE.equals(mt.getIsDebit()));

            if (mt.getTransactionDate() != null) {
                dto.setTransactionDate(mt.getTransactionDate().atStartOfDay());
            } else {
                log.warn("Transaction date is null for RRN: {}", mt.getRrn());
            }

            // ── NEW: carry ATM + UPI extras forward ──────────────────────────
            dto.setAtmTime(mt.getAtmTime());
            dto.setAtmTerminalNo(mt.getAtmTerminalNo());
            dto.setPayeeVpa(mt.getPayeeVpa());

            String amountStr = Boolean.TRUE.equals(mt.getIsDebit())
                    ? mt.getWithdrawal() : mt.getDeposit();
            try {
                dto.setAmount(Double.parseDouble(
                        amountStr != null ? amountStr.trim() : "0"));
            } catch (NumberFormatException e) {
                dto.setAmount(0.0);
            }

            Object postDate = mt.getPostDate();
            if (postDate instanceof LocalDateTime) {
                dto.setTransactionDate((LocalDateTime) postDate);
            } else if (postDate instanceof LocalDate) {
                dto.setTransactionDate(((LocalDate) postDate).atStartOfDay());
            } else if (postDate instanceof java.sql.Timestamp) {
                dto.setTransactionDate(
                        ((java.sql.Timestamp) postDate).toLocalDateTime());
            } else if (postDate instanceof String) {
                try {
                    LocalDate d = LocalDate.parse((String) postDate,
                            DateTimeFormatter.ofPattern("dd/MM/yy"));
                    dto.setTransactionDate(d.atStartOfDay());
                } catch (Exception ignored) {}
            }

            dtos.add(dto);
        }

        return dtos;
    }
}