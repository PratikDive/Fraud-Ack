package com.I4C.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import com.I4C.Dto.BankCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.I4C.Configuration.CbsConnectionManager;
import com.I4C.Dto.BankDetailsDto;
import com.I4C.Dto.CbsChequeBeneficiaryDto;
import com.I4C.Dto.CbsStatementRowDto;
import com.I4C.Service.BankConfigService;

import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class CbsRepository {

    @Autowired
    private CbsConnectionManager cbsConnectionManager;   // ← NEW: gives JdbcTemplate per bank

    @Autowired
    private BankConfigService bankConfigService;          // ← NEW: gives instNo per bank

    @Autowired
    private BankCode bankContext;                       // ← already exists from before

    // ── Helper: get the right JdbcTemplate + bank config for current bank ──
    private JdbcTemplate cbsJdbcTemplate() {
        return cbsConnectionManager.getJdbcTemplate(bankContext.getCode());
    }

    private BankDetailsDto currentBank() {
        return bankConfigService.getByBankCode(bankContext.getCode());
    }

    // ── RRN validation — instNo now comes from current bank, not @Value ───
    public boolean validateRrn(String rrn) {

        String instNo = currentBank().getInstNo();

        String sql = "SELECT " +
                "  CASE " +
                "    WHEN EXISTS ( " +
                "      SELECT 1 FROM UPIA WHERE INST_NO = ? AND RR_NO = ? " +
                "      UNION ALL " +
                "      SELECT 1 FROM IMPA WHERE INST_NO = ? AND RR_NO = ? " +
                "      UNION ALL " +
                "      SELECT 1 FROM IMPR WHERE INST_NO = ? AND RR_NO = ? " +
                "      UNION ALL " +
                "      SELECT 1 FROM UPIR WHERE INST_NO = ? AND RR_NO = ? " +
                "    ) " +
                "    THEN 'Success' ELSE 'Fail' " +
                "  END AS status " +
                "FROM dual";

        String status = cbsJdbcTemplate().queryForObject(
                sql, String.class,
                instNo, rrn, instNo, rrn, instNo, rrn, instNo, rrn);

        return "Success".equals(status);
    }

    // ── Account statement — same as before, just routed through dynamic pool ─
    public List<CbsStatementRowDto> getAccountStatement(String accountNumber,
                                                        String branchCode,
                                                        LocalDate transactionDate) {

        String instNo = currentBank().getInstNo();
        String acctNo = formatAccountNumber(accountNumber);
//        long postDateBinary = ChronoUnit.DAYS.between(
//                LocalDate.of(1899, 12, 31), transactionDate);

        LocalDate tDate = transactionDate;

        long tMinus1 = ChronoUnit.DAYS.between(LocalDate.of(1899, 12, 31), tDate.minusDays(1));
        long tPlus1  = ChronoUnit.DAYS.between(LocalDate.of(1899, 12, 31), tDate.plusDays(1));

        log.info("CBS statement query → bankCode: {}, acctNo: {}, branchCode: {}",
                bankContext.getCode(), acctNo, branchCode);

        String sql =
                "SELECT " +
                        "  i.acct_no, " +
                        "  i.rec_no, " +
                        "  i.tran_date + TO_DATE('31-DEC-1899','DD-MON-YYYY') AS TRAN_DATE, " +
                        "  i.post_date + TO_DATE('31-DEC-1899','DD-MON-YYYY') AS POST_DATE, " +
                        "  SUBSTR(baseconv.Convdata(i.var_area,9,8), -5) AS brch_no, " +
                        "  i.post_time, " +
                        "  i.jrnl_no, " +
                        "  i.tran_type, " +
                        "  baseconv.Convdata(i.var_area,17,4) AS TRNCODE, " +
                        "  baseconv.Convdata(i.var_area,33,8,3) AS AMOUNT, " +
                        "  baseconv.Convdata(i.var_area,41,8,3) AS BALANCE, " +
                        "  baseconv.Convdata(i.var_area,50,8,3) AS ARREARS, " +
                        "  RPAD(DECODE(i.tran_type, 20, " +
                        "       REPLACE(REPLACE(SUBSTR(i.var_area,13,50),CHR(13),','),CHR(10),','), " +
                        "       1, (SELECT RPAD(TRIM(' ' FROM text),20,' ') FROM txop " +
                        "           WHERE key_1 = '003'||LPAD(baseconv.Convdata(i.var_area,17,4),6,'0')||'TCSH01'), " +
                        "       ' '),50,' ') AS NARRATION, " +
                        "  (SELECT f.IFSC_CODE FROM IFSC f WHERE f.BRANCH_CODE = ?) AS IFSC_CODE, " +
                        "  CASE WHEN baseconv.Convdata(i.var_area,33,8,3) < 0 " +
                        "       THEN 'DEBIT' ELSE 'CREDIT' END AS AMOUNT_TYPE, " +
                        "  d.CHQ_NO " +
                        "FROM inct i " +
                        "LEFT JOIN iprd d ON (i.ACCT_NO = d.ACCT_NO) " +
                        "WHERE i.acct_no = ? " +
                        "  AND i.tran_type IN (1,20) " +
                        "  AND i.post_date BETWEEN ? AND ?" +
                        "  AND i.inst_no = ? " +
                        "ORDER BY i.post_date ASC, i.post_time ASC";



        List<CbsStatementRowDto> response = cbsJdbcTemplate().query(
                sql,
                statementRowMapper,
                branchCode,
                acctNo,
                tMinus1,
                tPlus1,
                instNo
        );

//        log.info(
//                "CBS statement query completed -> acctNo: {}, recordCount: {}",
//                acctNo,
//                response.size()
//        );
//
//        response.forEach(row ->
//                log.info("CBS statement response row -> {}", row)
//        );



        return response;
    }

    public Optional<CbsChequeBeneficiaryDto> getChequeBeneficiaryDetails(String chqNo) {

        String sql =
                "SELECT i.JOURNAL_DATE, i.INSTR_AMT, i.ACCT_NO, i.ISSUE_BRCH, " +
                        "       (SELECT t.TELLER_NAME FROM telm t " +
                        "        WHERE t.TELLER_NO = LPAD(c.ICDD_TELLER_NO,16,'0') " +
                        "        FETCH FIRST 1 ROWS ONLY) AS TELLER_NAME, " +
                        "       i.CHQ_NO, " +
                        "       (SELECT c.IFSC_CODE FROM ifsc c " +
                        "        WHERE c.BRANCH_CODE = i.ISSUE_BRCH " +
                        "        FETCH FIRST 1 ROWS ONLY) AS IFSC_CODE, " +
                        "       (SELECT b.BR_NAME FROM brhm b " +
                        "        WHERE SUBSTR(b.KEY_1, -5) = LPAD(i.ISSUE_BRCH, 5, '0') " +
                        "        FETCH FIRST 1 ROWS ONLY) AS BR_NAME, " +
                        "       i.PAYEE_BRCH, i.PAYEE_NAME " +
                        "FROM iprd i " +
                        "LEFT JOIN icdd c ON i.JOURNAL_NO = c.ICDD_JRNL_NO " +
                        "WHERE i.CHQ_NO = ?";

        List<CbsChequeBeneficiaryDto> results =
                cbsJdbcTemplate().query(sql, chequeBeneficiaryRowMapper, chqNo);

        results.forEach(row ->
                log.info("CBS statement response row -> {}", row)
        );

        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    private String formatAccountNumber(String accountNumber) {
        String withoutLastDigit = accountNumber.substring(0, accountNumber.length() - 1);
        return String.format("%016d", Long.parseLong(withoutLastDigit));
    }

    private final RowMapper<CbsStatementRowDto> statementRowMapper = (rs, rowNum) -> {
        CbsStatementRowDto dto = new CbsStatementRowDto();
        dto.setAcctNo(rs.getString("ACCT_NO"));
        dto.setRecNo(rs.getBigDecimal("REC_NO"));

        java.sql.Date tranDate = rs.getDate("TRAN_DATE");
        if (tranDate != null) dto.setTranDate(tranDate.toLocalDate());

        java.sql.Date postDate = rs.getDate("POST_DATE");
        if (postDate != null) dto.setPostDate(postDate.toLocalDate());

        dto.setBrchNo(rs.getString("BRCH_NO"));
        dto.setPostTime(rs.getBigDecimal("POST_TIME"));
        dto.setJrnlNo(rs.getBigDecimal("JRNL_NO"));
        dto.setTranType(rs.getInt("TRAN_TYPE"));
        dto.setTrnCode(rs.getString("TRNCODE"));
        dto.setAmount(rs.getBigDecimal("AMOUNT"));
        dto.setBalance(rs.getBigDecimal("BALANCE"));
        dto.setArrears(rs.getBigDecimal("ARREARS"));
        dto.setNarration(rs.getString("NARRATION"));
        dto.setIfscCode(rs.getString("IFSC_CODE"));
        dto.setAmountType(rs.getString("AMOUNT_TYPE"));
        dto.setChqNo(rs.getString("CHQ_NO"));
        return dto;
    };

    private final RowMapper<CbsChequeBeneficiaryDto> chequeBeneficiaryRowMapper = (rs, rowNum) -> {
        CbsChequeBeneficiaryDto dto = new CbsChequeBeneficiaryDto();
        Long cbsDate = rs.getLong("JOURNAL_DATE");
        if (!rs.wasNull()) {
            LocalDate journalDate = LocalDate.of(1899, 12, 31)
                    .plusDays(cbsDate);

            dto.setJournalDate(journalDate);
        }
        dto.setInstrAmt(rs.getBigDecimal("INSTR_AMT"));
        dto.setAcctNo(rs.getString("ACCT_NO"));
        dto.setIssueBrch(rs.getString("ISSUE_BRCH"));
        dto.setTellerName(rs.getString("TELLER_NAME"));
        dto.setChqNo(rs.getString("CHQ_NO"));
        dto.setIfscCode(rs.getString("IFSC_CODE"));
        dto.setBrName(rs.getString("BR_NAME"));
        dto.setPayeeBrch(rs.getString("PAYEE_BRCH"));
        dto.setPayeeName(rs.getString("PAYEE_NAME"));
        return dto;
    };


}