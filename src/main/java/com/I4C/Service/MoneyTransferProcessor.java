package com.I4C.Service;

import com.I4C.Dto.*;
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

        //for other payment modes like IMPS and UPI
        transferTxn.setPayeeBank("SBI");
        transferTxn.setPayeeBankCode(36);


        //For Setting Bank Name And Bank Code



        if ("NEFT".equalsIgnoreCase(txnObj.getTransactionType()) 
            || "RTGS".equalsIgnoreCase(txnObj.getTransactionType())
        || "IMPS".equalsIgnoreCase(txnObj.getTransactionType())
        || "UPI".equalsIgnoreCase((txnObj.getTransactionType()))){
            
            PaymentService service = paymentServiceFactory.getService(txnObj.getTransactionType());
            TransactionResponseDTO accountAndIfsc = null;
            try {
                 accountAndIfsc = service.fetchAccountAndIfsc(tokenService.getToken(request), txnObj, request);
            }catch (HttpClientErrorException.Unauthorized e){
                tokenService.invalidateToken();
                accountAndIfsc = service.fetchAccountAndIfsc(tokenService.getToken(request), txnObj, request);
            }


            transferTxn.setPayeeAccountNumber(accountAndIfsc.getAccountNumber());
            transferTxn.setIfscCode(accountAndIfsc.getIfsc());
            if(accountAndIfsc.getBank() != null) {
                transferTxn.setPayeeBank(accountAndIfsc.getBank());
            }

            if ("NEFT".equalsIgnoreCase(txnObj.getTransactionType())){
                NeftIfscResponseDto responseDto = neftIfscService.responseDto(tokenService.getToken(request), accountAndIfsc.getIfsc());
                if(responseDto.getResponse().getBankName() == null || responseDto.getResponse().getBankName().isEmpty()) {
                    transferTxn.setPayeeBank("SBI");
                }
                else {
                    transferTxn.setPayeeBank(responseDto.getResponse().getBankName());
                }

                if(responseDto.getResponse().getBankCode() == null || responseDto.getResponse().getBankCode().isEmpty()) {
                    transferTxn.setPayeeBankCode(36);
                }
                else {
                    transferTxn.setPayeeBankCode(Integer.parseInt(responseDto.getResponse().getBankCode()));
                }


            }

            if ("RTGS".equalsIgnoreCase(txnObj.getTransactionType())){
                RtgsIfscResponseDto responseDto = rtgsIfsService.responseDto(tokenService.getToken(request), accountAndIfsc.getIfsc());

                if(responseDto.getResponse().getBankName() == null || responseDto.getResponse().getBankName().isEmpty()) {
                    transferTxn.setPayeeBank("SBI");
                }
                else {
                    transferTxn.setPayeeBank(responseDto.getResponse().getBankName());
                }

                if(responseDto.getResponse().getBankCode() == null || responseDto.getResponse().getBankCode().isEmpty()) {
                    transferTxn.setPayeeBankCode(36);
                }
                else {
                    transferTxn.setPayeeBankCode(Integer.parseInt(responseDto.getResponse().getBankCode()));
                }
//                transferTxn.setPayeeBank(responseDto.getResponse().getBankName());
//                transferTxn.setPayeeBankCode(Integer.parseInt(responseDto.getResponse().getBankCode()));
            }

        }



        transferTxn.setAmount(txnObj.getAmount());
        transferTxn.setTransactionDatetime(request.getTransactionDateTime());
        transferTxn.setDisputedAmount(txnObj.getDisputeAmount());
        transferTxn.setPhoneNumber(request.getMobileNumber());
        transferTxn.setEmail("abc@gmail.com");
//        transferTxn.setPanNumber(request.getPanNumber());
        transferTxn.setPanNumber("GOUPD2779Q");
        transferTxn.setRootAccountNumber(request.getAccountNumber());
        transferTxn.setRootRrnTransactionId(request.getRrnTransactionId());
//        transferTxn.setRootBankId(request.getBankCode());
        transferTxn.setRootBankId(541);
        transferTxn.setRemarks("Successfully added");
        transferTxn.setRootEffectiveBalance(request.getBalance());
        if (request.getIfscCode() ==null || request.getIfscCode().isEmpty()){
            transferTxn.setRootIfscCode("IFSC18454");
        }
        else {
            transferTxn.setRootIfscCode(request.getIfscCode());
        }

        transferTxn.setType(txnObj.getTransactionType());

        if(transferTxn.getPayeeAccountNumber() == null){
            transferTxn.setPayeeAccountNumber("118036987412");
        }

        if (transferTxn.getIfscCode() == null){
            transferTxn.setIfscCode("IFSC4105");
        }



        return transferTxn;


    }
}