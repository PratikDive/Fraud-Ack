package com.I4C.Service;

import java.util.List;

import com.I4C.Dao.BankDetailDao;
import com.I4C.Dto.BankDetailsDto;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class BankDetailService {
    private BankDetailDao bankDetailDao;

    public List<BankDetailsDto> fetchActiveBankDetails() {
        List<BankDetailsDto> bankDetails = bankDetailDao.getBankDetails();
        return bankDetails;

    }

}
