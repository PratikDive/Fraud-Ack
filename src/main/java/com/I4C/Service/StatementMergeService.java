package com.I4C.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.I4C.Dto.Coll;
import com.I4C.Dto.MergedStatement;
import com.I4C.Dto.MergedTransaction;
import com.I4C.Dto.NewPrintStatementData;
import com.I4C.Dto.StatementResponse;
import com.I4C.Dto.TransactionDTO;

@Service
public class StatementMergeService {

    // In-memory store: RRN → List of transactions
    private final Map<String, List<Coll>> transactionStore = new HashMap<>();


    // Extract RRN from Stmtdesc
    public String extractRRN(String description) {
        if (description == null) return null;

        // First try to match NEFT/RTGS UTR (alphanumeric, often 12–16 chars)
        Pattern utrPattern = Pattern.compile("\\b[A-Z0-9]{12,}\\b");
        Matcher utrMatcher = utrPattern.matcher(description);
        if (utrMatcher.find()) {
            return utrMatcher.group();
        }

        // Otherwise match numeric RRN (9+ digits)
        Pattern rrnPattern = Pattern.compile("\\b\\d{9,}\\b");
        Matcher rrnMatcher = rrnPattern.matcher(description);
        if (rrnMatcher.find()) {
            return rrnMatcher.group();
        }

        return null;
    }


    @SuppressWarnings("unused")
    private String detectTransactionType(List<String> descriptions) {
        for (String desc : descriptions) {
            String upper = desc.toUpperCase();
            if (upper.contains("UPI")) return "UPI";
            if (upper.contains("IMPS")) return "IMPS";
            if (upper.contains("NEFT")) return "NEFT";
            if (upper.contains("RTGS")) return "RTGS";
            if (upper.contains("ATM")) return "ATM";
        }
        return "OTHER";
    }

    //Statement Segregation
//    public MergedStatement mergeTransactions(StatementResponse response) {
//        List<MergedTransaction> mergedList = new ArrayList<>();
//        String ifscCode = null;
//
//        if (response == null || response.getResponse() == null
//            || response.getResponse().getNewPrintStatementData() == null) {
//            return new MergedStatement(); // empty
//        }
//
//        // Pass 1: Extract IFSC once and break out immediately
//        outerLoop:
//        for (NewPrintStatementData block : response.getResponse().getNewPrintStatementData()) {
//            if (block.getColl() == null) continue;
//
//            for (Coll entry : block.getColl()) {
//                if ("00".equals(entry.getHeaderIndicator1())) {
//                    ifscCode = entry.getIfscCode();
//                    break outerLoop; // stop scanning for IFSC completely
//                }
//            }
//        }
//
//        // Pass 2: Process transactions only ("01" entries)
//        for (NewPrintStatementData block : response.getResponse().getNewPrintStatementData()) {
//            if (block.getColl() == null) continue;
//
//            MergedTransaction currentTx = null;
//
//            for (Coll entry : block.getColl()) {
//                if (!"01".equals(entry.getHeaderIndicator1())) continue;
//
//                boolean isFinancial = (entry.getDep() != null && !entry.getDep().isBlank()) ||
//                                      (entry.getWdl() != null && !entry.getWdl().isBlank());
//
//                if (isFinancial) {
//                    if (currentTx != null) {
//                        currentTx.setType(detectTransactionType(currentTx.getDescriptions()));
//                        mergedList.add(currentTx);
//                    }
//
//                    currentTx = new MergedTransaction();
//                    currentTx.setPostDate(entry.getPostdate());
//                    currentTx.setValueDate(entry.getValuedate());
//                    currentTx.setWithdrawal(entry.getWdl());
//                    currentTx.setDeposit(entry.getDep());
//                    currentTx.setBalance(entry.getBal());
//                    if (entry.getStmtdesc() != null && !entry.getStmtdesc().isBlank()) {
//                        currentTx.getDescriptions().add(entry.getStmtdesc());
//                    }
//                } else if (currentTx != null) {
//                    if (entry.getStmtdesc() != null && !entry.getStmtdesc().isBlank()) {
//                        currentTx.getDescriptions().add(entry.getStmtdesc());
//                        String rrn = extractRRN(entry.getStmtdesc());
//                        if (rrn != null) {
//                            currentTx.setRrn(rrn);
//                        }
//                    }
//                }
//            }
//
//            if (currentTx != null) {
//                currentTx.setType(detectTransactionType(currentTx.getDescriptions()));
//                mergedList.add(currentTx);
//            }
//        }
//
//        // Build result object
//        MergedStatement result = new MergedStatement();
//        result.setIfscCode(ifscCode);
//        result.setTransactions(mergedList);
//        return result;
//    }


    public MergedStatement mergeTransactions(StatementResponse response) {
        List<MergedTransaction> mergedList = new ArrayList<>();
        String ifscCode = null;

        if (response == null || response.getResponse() == null
                || response.getResponse().getNewPrintStatementData() == null) {
            return new MergedStatement(); // empty
        }

        // Pass 1: Extract IFSC once
        outerLoop:
        for (NewPrintStatementData block : response.getResponse().getNewPrintStatementData()) {
            if (block.getColl() == null) continue;
            for (Coll entry : block.getColl()) {
                if ("00".equals(entry.getHeaderIndicator1())) {
                    ifscCode = entry.getIfscCode();
                    break outerLoop;
                }
            }
        }

        // Pass 2: Process all blocks together
        MergedTransaction currentTx = null;
        int totalEntries = 0, onesEntries = 0, mergedCount = 0;

        for (NewPrintStatementData block : response.getResponse().getNewPrintStatementData()) {
            if (block.getColl() == null) continue;

            for (Coll entry : block.getColl()) {
                totalEntries++;
                if (!"01".equals(entry.getHeaderIndicator1())) continue;
                onesEntries++;

                boolean isFinancial = (entry.getDep() != null && !entry.getDep().isBlank()) ||
                        (entry.getWdl() != null && !entry.getWdl().isBlank());

                if (isFinancial) {
                    // Close previous transaction if any
                    if (currentTx != null) {
                        currentTx.setType(detectTransactionType(currentTx.getDescriptions()));
                        mergedList.add(currentTx);
                        mergedCount++;
                    }

                    // Start new transaction
                    currentTx = new MergedTransaction();
                    currentTx.setPostDate(entry.getPostdate());
                    currentTx.setValueDate(entry.getValuedate());
                    currentTx.setWithdrawal(entry.getWdl());
                    currentTx.setDeposit(entry.getDep());
                    currentTx.setBalance(entry.getBal());
                }

                // Always attach description (before or after financial)
                if (entry.getStmtdesc() != null && !entry.getStmtdesc().isBlank()) {
                    if (currentTx == null) {
                        // If description comes before any financial line, buffer it
                        currentTx = new MergedTransaction();
                    }
                    currentTx.getDescriptions().add(entry.getStmtdesc());
                    String rrn = extractRRN(entry.getStmtdesc());
                    if (rrn != null) currentTx.setRrn(rrn);
                }
            }
        }

        // Flush last transaction
        if (currentTx != null) {
            currentTx.setType(detectTransactionType(currentTx.getDescriptions()));
            mergedList.add(currentTx);
            mergedCount++;
        }

        // Debug summary
        System.out.println("Total entries scanned: " + totalEntries);
        System.out.println("Entries with HeaderIndicator1='01': " + onesEntries);
        System.out.println("Merged transactions created: " + mergedCount);

        // Build result
        MergedStatement result = new MergedStatement();
        result.setIfscCode(ifscCode);
        result.setTransactions(mergedList);
        return result;
    }


    private double safeParseDouble(String value) {
        if (value == null || value.isBlank()) {
            return 0.0;
        }
        try {
            // Remove any non-numeric characters except dot and minus
            String cleaned = value.replaceAll("[^0-9.-]", "");
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException e) {
            // Log and fallback
            System.err.println("Failed to parse double from: " + value);
            return 0.0;
        }
    }

    //TYPE SEGREGATION
    private static final Map<String, String> keywordToType = new HashMap<>();

    static {
        keywordToType.put("UPI", "UPI");
        keywordToType.put("IMPS", "IMPS");
        keywordToType.put("NEFT", "NEFT");
        keywordToType.put("RTGS", "RTGS");
        keywordToType.put("MOB", "MOB");
        keywordToType.put("ATM", "ATM");
        keywordToType.put("POS", "POS");
        keywordToType.put("CHQ", "CHQ");   // or "CHQ" if you want distinct
        keywordToType.put("AEPS", "AEPS");
    }

    private String resolveTransactionType(MergedTransaction mt) {
        String rrn = mt.getRrn() != null ? mt.getRrn().trim() : "";
        String description = mt.getDescriptions() != null ? mt.getDescriptions().toString().toUpperCase() : "";

        // Check RRN prefixes first
        if (!rrn.isEmpty()) {
            if (rrn.startsWith("411")) return "UPI";
            if (rrn.startsWith("412")) return "IMPS";
        }

        // Then check keywords in description
        for (Map.Entry<String, String> entry : keywordToType.entrySet()) {
            if (description.contains(entry.getKey())) {
                return entry.getValue();
            }
        }

        return "MOB";
    }

    //UPI HANDLE SEGREGATION
    private String extractUpiHandle(String description) {
        if (description == null) return null;

        // Normalize spacing
        String desc = description.toUpperCase();

        // Look for "UPI" followed by digits and then a handle
        // Example: "UPI  563207255622 paytmqrbv544xnc5p@payt"
        Pattern pattern = Pattern.compile("UPI\\s+\\d+\\s+([\\w.@]+)");
        Matcher matcher = pattern.matcher(desc);
        if (matcher.find()) {
            return matcher.group(1); // the UPI handle
        }
        return null;
    }


    public List<TransactionDTO> convertToTransactionDTOs(List<MergedTransaction> mergedTransactions) {
        List<TransactionDTO> txnDtos = new ArrayList<>();

        for (MergedTransaction mt : mergedTransactions) {
            TransactionDTO dto = new TransactionDTO();
            dto.setRrn(mt.getRrn());

            double amount = 0.0;
            if (mt.getWithdrawal() != null && !mt.getWithdrawal().isBlank()) {
                amount = safeParseDouble(mt.getWithdrawal());
                dto.setDebit(true);
            } else if (mt.getDeposit() != null && !mt.getDeposit().isBlank()) {
                amount = safeParseDouble(mt.getDeposit());
                dto.setDebit(false);
            }
            dto.setAmount(amount);

            // ✅ Handle postDate conversion safely
            Object postDate = mt.getPostDate();
            if (postDate != null) {
                if (postDate instanceof LocalDateTime) {
                    dto.setTransactionDate((LocalDateTime) postDate);
                } else if (postDate instanceof java.sql.Timestamp) {
                    dto.setTransactionDate(((java.sql.Timestamp) postDate).toLocalDateTime());
                } else if (postDate instanceof java.util.Date) {
                    dto.setTransactionDate(((java.util.Date) postDate)
                            .toInstant()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime());
                } else if (postDate instanceof String) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yy");
                    LocalDate date = LocalDate.parse(mt.getPostDate(), formatter);
                    dto.setTransactionDate(date.atStartOfDay());
                }
            }

            dto.setBalanceAfterTxn(safeParseDouble(mt.getBalance()));

            // ✅ Derive transaction type
            dto.setTransactionType(resolveTransactionType(mt));

            if ("UPI".equals(dto.getTransactionType())) {
                dto.setUpiHandle(extractUpiHandle(mt.getDescriptions().toString()));
            }

            if ("ATM".equalsIgnoreCase(dto.getTransactionType())) {
                dto.setTerminalNumber(getLastSegment(mt.getDescriptions().toString()));
            }

            txnDtos.add(dto);
        }

        return txnDtos;
    }


    public static String getLastSegment(String input) {

        if (input == null || input.trim().isEmpty()) {
            return null;
        }

        String[] parts = input.trim().split("\\s+");
        String last = parts[parts.length - 1];

        // Remove any non-alphanumeric characters like ]
        return last.replaceAll("[^a-zA-Z0-9]", "");

    }


    public void printMergedTransactions(List<MergedTransaction> mergedList) {
        mergedList.forEach(tx -> {
            String rrnLabel;
            if ("NEFT".equalsIgnoreCase(tx.getType()) || "RTGS".equalsIgnoreCase(tx.getType())) {
                rrnLabel = tx.getType() + " UTR: " + (tx.getRrn() != null ? tx.getRrn() : "N/A");
            } else if ("ATM".equalsIgnoreCase(tx.getType())) {
                rrnLabel = tx.getType() + " Ref: " + (tx.getRrn() != null ? tx.getRrn() : "N/A");
            } else {
                rrnLabel = tx.getType() + " RRN: " + (tx.getRrn() != null ? tx.getRrn() : "N/A");
            }

            System.out.println(rrnLabel);
            System.out.println("  Postdate: " + (tx.getPostDate() != null ? tx.getPostDate() : "N/A")
                    + ", Valuedate: " + (tx.getValueDate() != null ? tx.getValueDate() : "N/A"));
            System.out.println("  Descriptions: " + String.join(" | ", tx.getDescriptions()));
            System.out.println("  Wdl: " + (tx.getWithdrawal() != null ? tx.getWithdrawal() : "N/A")
                    + ", Dep: " + (tx.getDeposit() != null ? tx.getDeposit() : "N/A")
                    + ", Bal: " + (tx.getBalance() != null ? tx.getBalance() : "N/A"));
            System.out.println();
        });
    }


}
