package com.I4C.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.I4C.Dto.AccountValidationApiResponse;
import com.I4C.Dto.AcknowlegementCoreDetailsDto;
import com.I4C.Dto.BankDetailsDto;
import com.I4C.Service.transaction.AccountValidationApiService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountValidationService {

    private final AccountValidationApiService accountValidationApiService;

    @Value("${sponsor.bank.accountValidation}")
    String bankName;

    public AccountValidationApiResponse<?> accountValidate(AcknowlegementCoreDetailsDto PendingRequest, BankDetailsDto bankDetailsDto) {


        AccountValidationApiResponse<?> validateAccountNumber = accountValidationApiService.validateAccountNumber(PendingRequest, bankDetailsDto);

        return validateAccountNumber;
    }

}
