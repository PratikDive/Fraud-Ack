package com.I4C.Service;

import com.I4C.Dao.BankCodeDetailDao;
import com.I4C.Dao.BankDetailDao;
import com.I4C.Dto.BankCodeDetailsDto;
import com.I4C.Dto.BankDetailsDto;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class BankConfigService {

    @Autowired
    private BankDetailDao bankDetailDao;

    @Autowired
    private BankCodeDetailDao bankCodeDetailDao;


    private List<BankDetailsDto> bankList = new ArrayList<>();
    private List<BankCodeDetailsDto> bankList1 = new ArrayList<>();

    @PostConstruct
    public void loadBankConfigs() {
        bankList = bankDetailDao.getBankDetails();
        log.info("✅ Loaded banks: {}", bankList.size());
    }

    @PostConstruct
    public void loadBankCodeConfigs() {
        bankList1 = bankCodeDetailDao.getBankCodeDetails();
    }


    public List<BankDetailsDto> getAllBanks() {
        return bankList;
    }

    public List<BankCodeDetailsDto> getAllBankCodes() {
        return bankList1;
    }

    public BankDetailsDto getByBankCode(Integer bankCode) {
        return bankList.stream()
                .filter(b -> b.getBankCode() == bankCode)
                .findFirst()
                .orElse(null);
    }

    public BankDetailsDto getByBankUrl(String bankUrlCode) {
        return bankList.stream()
                .filter(b -> Objects.equals(b.getBankUrlCode(), bankUrlCode))
                .findFirst()
                .orElse(null);
    }


    public BankCodeDetailsDto getDetailsByBankUrlCode(String bankUrlCode) {
        return bankList1.stream()
                .filter(b -> Objects.equals(b.getCode(), bankUrlCode))
                .findFirst()
                .orElse(null);
    }

    public void refresh() {
        loadBankConfigs();
    }



}
