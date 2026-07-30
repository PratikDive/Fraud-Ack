package com.I4C.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.I4C.Dto.CbsStatementRowDto;
import com.I4C.Dto.MergedStatement;
import com.I4C.Dto.MergedTransaction;
import com.I4C.Dto.TransactionDTO;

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

        if (financialRow == null) {
            log.debug("No TRAN_TYPE=1 row, skipping JRNL_NO: {}", group.get(0).getJrnlNo());
            return null;
        }

        String type = null;
        String rrn = null;

        // ── NEW: CHEQUE check — narration lives in TRAN_TYPE=1 itself ─────────
        String financialNarration = financialRow.getNarration();
        if (financialNarration != null &&
                (financialNarration.toUpperCase().contains("CHEQUE")
                        || financialNarration.toUpperCase().contains("CHQ"))) {

            type = "CHQ";
            rrn = financialRow.getChqNo();   // CHQ_NO carried forward as "rrn"

            log.debug("JRNL_NO {} → CHEQUE detected, CHQ_NO: {}",
                    financialRow.getJrnlNo(), rrn);

        } else {
            // ── Existing logic: scan TRAN_TYPE=20 for UPI/IMPS/RTGS/NEFT/ATM ───
            List<CbsStatementRowDto> narrationRows = group.stream()
                    .filter(r -> r.getTranType() == 20)
                    .collect(Collectors.toList());

            for (CbsStatementRowDto row : narrationRows) {
                String[] parsed = parseNarration(row.getNarration());
                if (parsed != null) {
                    type = parsed[0];
                    rrn = parsed[1];
                    break;
                }
            }
        }

        if (type == null) {
            log.debug("No recognized type for JRNL_NO: {}, skipping", financialRow.getJrnlNo());
            return null;
        }

        MergedTransaction txn = new MergedTransaction();
        txn.setType(type);
        txn.setRrn(rrn);

        if (financialRow.getPostDate() != null) {
            txn.setPostDate(String.valueOf(financialRow.getPostDate()));
        }
        txn.setIfscCode(financialRow.getIfscCode());

        BigDecimal balance = financialRow.getBalance();
        txn.setBalance(balance != null ? balance.toPlainString() : "0");

        BigDecimal amount = financialRow.getAmount();
        String amountType = financialRow.getAmountType();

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

    private String[] parseNarration(String narration) {
        if (narration == null || narration.isBlank()) return null;

        String trimmed = narration.trim();
        String upper = trimmed.toUpperCase();

        // ── IMPS: "IMPS/610919024492/..." or "IMPS 610919024492 ..." ──────
        if (upper.startsWith("IMPS")) {
            // Try slash separator first: IMPS/RRN/...
            Pattern slashPattern = Pattern.compile("IMPS[/ ]+([0-9]{9,12})");
            Matcher m = slashPattern.matcher(upper);
            if (m.find()) {
                log.info("IMPS trace RRN found in statement " + m);
                return new String[]{"IMPS", m.group(1)};
            }
        }

        // ── UPI: "UPI  588498209124 ..." ──────────────────────────────────
        if (upper.startsWith("UPI")) {
            String rrn = extractNumericRrn(trimmed);
            if (rrn != null) {
                return new String[]{"UPI", rrn};
            }
        }

        // ── RTGS: "RTGS ishmart technogl GSCBH26109910049 ..." ────────────
        // UTR pattern: 4 uppercase letters + 12+ alphanumeric = 16+ chars
        if (upper.startsWith("RTGS")) {
            String utr = extractAlphanumericUtr(trimmed);
            if (utr != null) {
                return new String[]{"RTGS", utr};
            }
        }

        // ── NEFT: similar UTR format ───────────────────────────────────────
        if (upper.startsWith("NEFT")) {
            String utr = extractAlphanumericUtr(trimmed);
            if (utr == null) utr = extractNumericRrn(trimmed); // fallback
            if (utr != null) {
                return new String[]{"NEFT", utr};
            }
        }

        // ── ATM: contains ATM keyword + numeric RRN ───────────────────────
        if (upper.contains("ATM")) {
            String rrn = extractNumericRrn(trimmed);
            if (rrn != null) {
                return new String[]{"ATM", rrn};
            }
        }

        // No recognized type → skip this narration row
        return null;
    }

    // 9 to 12 digit numeric RRN
    // e.g., "588498209124" from "UPI  588498209124 8140196686-j9ad@ybl"
    private String extractNumericRrn(String narration) {
        Pattern p = Pattern.compile("\\b(\\d{9,12})\\b");
        Matcher m = p.matcher(narration);
        if (m.find()){
            log.info("UPI trace RRN found in statement " + m);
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
    public List<TransactionDTO> convertToTransactionDTOs(
            List<MergedTransaction> mergedTransactions) {

        List<TransactionDTO> dtos = new ArrayList<>();

        for (MergedTransaction mt : mergedTransactions) {
            TransactionDTO dto = new TransactionDTO();

            dto.setRrn(mt.getRrn());
            dto.setTransactionType(mt.getType());
            dto.setIsDebit(mt.getIsDebit());

            // Amount: debit uses withdrawal, credit uses deposit
            String amountStr = mt.getIsDebit()
                    ? mt.getWithdrawal()
                    : mt.getDeposit();
            try {
                dto.setAmount(Double.parseDouble(
                        amountStr != null ? amountStr.trim() : "0"));
            } catch (NumberFormatException e) {
                dto.setAmount(0.0);
            }

            // PostDate: now comes as LocalDate from CBS DB
            Object postDate = mt.getPostDate();
            if (postDate instanceof LocalDateTime) {
                dto.setTransactionDate((LocalDateTime) postDate);
            } else if (postDate instanceof LocalDate) {
                // ← handles new CBS DB path
                dto.setTransactionDate(((LocalDate) postDate).atStartOfDay());
            } else if (postDate instanceof java.sql.Timestamp) {
                dto.setTransactionDate(
                        ((java.sql.Timestamp) postDate).toLocalDateTime());
            } else if (postDate instanceof String) {
                try {
                    LocalDate d = LocalDate.parse((String) postDate);
                    dto.setTransactionDate(d.atStartOfDay());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            dtos.add(dto);
        }

        return dtos;
    }
}