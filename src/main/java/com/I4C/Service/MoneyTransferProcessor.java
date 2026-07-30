package com.I4C.Service;

import com.I4C.Dto.*;
import com.I4C.Repository.BankIfscDetailsRepo;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;

import com.I4C.Dao.PaymentService;
import com.I4C.Dao.TransactionProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;


@Service
@Slf4j
//@RequiredArgsConstructor
public class MoneyTransferProcessor implements TransactionProcessor<MoneyTransferDTO> {

    @Autowired
    private BankConfigService configService;

    @Autowired
    private BankCode bankCode;

    @Autowired
    private BankIfscDetailsRepo ifscDetailsRepo;

    private final PaymentServiceFactory paymentServiceFactory;
    private final NeftIfscService neftIfscService;
    private final RtgsIfsService rtgsIfsService;
    private final TokenService tokenService;


    public MoneyTransferProcessor(
            PaymentServiceFactory paymentServiceFactory,
            NeftIfscService neftIfscService,
            RtgsIfsService rtgsIfsService, TokenService tokenService
    ) {
        this.paymentServiceFactory = paymentServiceFactory;
        this.neftIfscService = neftIfscService;
        this.rtgsIfsService = rtgsIfsService;
        this.tokenService = tokenService;
    }

    @Override
    public MoneyTransferDTO process(String token, DisputeRequestDTO request, TransactionDTO txnObj) {
        MoneyTransferDTO transferTxn = new MoneyTransferDTO();
        transferTxn.setRrnTransactionId(txnObj.getRrn());

        if ("NEFT".equalsIgnoreCase(txnObj.getTransactionType())
                || "RTGS".equalsIgnoreCase(txnObj.getTransactionType())
                || "IMPS".equalsIgnoreCase(txnObj.getTransactionType())
                || "UPI".equalsIgnoreCase((txnObj.getTransactionType()))) {

            PaymentService service = paymentServiceFactory.getService(txnObj.getTransactionType());
            TransactionResponseDTO accountAndIfsc = null;
            try {
                accountAndIfsc = service.fetchAccountAndIfsc(token, txnObj, request);
            } catch (HttpClientErrorException.Unauthorized e) {
                tokenService.invalidateToken();
                accountAndIfsc = service.fetchAccountAndIfsc(token, txnObj, request);
            }

            transferTxn.setPayeeAccountNumber(accountAndIfsc.getAccountNumber());
            transferTxn.setIfscCode(accountAndIfsc.getIfsc());

//            if ("NEFT".equalsIgnoreCase(txnObj.getTransactionType())) {
//                NeftIfscResponseDto responseDto = neftIfscService.responseDto(tokenService.getToken(request), accountAndIfsc.getIfsc());
//                transferTxn.setPayeeBank(responseDto.getResponse().getBankName() != null ? responseDto.getResponse().getBankName() : null);
//                transferTxn.setPayeeBankCode(Integer.parseInt(responseDto.getResponse().getBankCode() != null ? responseDto.getResponse().getBankCode() : "0"));
//            }
//
//            if ("RTGS".equalsIgnoreCase(txnObj.getTransactionType())) {
//                RtgsIfscResponseDto responseDto = rtgsIfsService.responseDto(tokenService.getToken(request), accountAndIfsc.getIfsc());
//                transferTxn.setPayeeBank(responseDto.getResponse().getBankName() != null ? responseDto.getResponse().getBankName() : null);
//                transferTxn.setPayeeBankCode(Integer.parseInt(responseDto.getResponse().getBankCode() != null ? responseDto.getResponse().getBankCode() : "0"));
//
//            }

        }

//        BankDetailsDto dto = configService.getByBankCode(bankCode.getCode());
//        BankCodeDetailsDto details =  configService.getDetailsByBankUrlCode(dto.getBankUrlCode());

        BankIfscDetailsDto bankDetails  =  ifscDetailsRepo.getBankDetails(transferTxn.getIfscCode());
        //for other payment modes like IMPS and UPI
        transferTxn.setPayeeBank(bankDetails.getCode() != null ? bankDetails.getCode() : "NA");
        transferTxn.setPayeeBankCode(bankDetails.getBankId());

        transferTxn.setAmount(txnObj.getAmount());
        transferTxn.setTransactionDatetime(request.getTransactionDateTime());
        transferTxn.setDisputedAmount(txnObj.getDisputeAmount());
        transferTxn.setPhoneNumber(request.getMobileNumber());
//        transferTxn.setEmail("");
        transferTxn.setPanNumber(request.getPanNumber());
        transferTxn.setRootAccountNumber(request.getAccountNumber());
        transferTxn.setRootRrnTransactionId(request.getRrnTransactionId());
        transferTxn.setRootBankId(request.getBankCode());
        transferTxn.setRemarks(request.getCheckBalance().contains("DR") ? "negative effective balance" : "Successfully added");
        transferTxn.setRootEffectiveBalance(request.getBalance());
        transferTxn.setRootIfscCode(request.getIfscCode());
        transferTxn.setType(txnObj.getTransactionType());


        return transferTxn;


    }
}