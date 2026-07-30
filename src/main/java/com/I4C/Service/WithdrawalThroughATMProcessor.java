package com.I4C.Service;

import com.I4C.Dao.PaymentService;
import com.I4C.Dao.TransactionProcessor;
import com.I4C.Dto.ATMTransactionDTO;
import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Dto.TransactionDTO;
import com.I4C.Dto.TransactionResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class WithdrawalThroughATMProcessor implements TransactionProcessor<ATMTransactionDTO> {

    private final PaymentServiceFactory paymentServiceFactory;

    @Override
    public ATMTransactionDTO process(String token, DisputeRequestDTO request, TransactionDTO txn) {
        ATMTransactionDTO atmTransactionDTO = new ATMTransactionDTO();


        if ("ATM".equalsIgnoreCase(txn.getTransactionType())) {
            PaymentService service = paymentServiceFactory.getService(txn.getTransactionType());
            TransactionResponseDTO atmDetails = service.fetchAccountAndIfsc(token, txn, request);
            atmTransactionDTO.setAtmId(atmDetails.getAtmId());
            atmTransactionDTO.setAtmOfBank(atmDetails.getAtmOfBank());
//            atmTransactionDTO.setAtmOfBank("Maharastra Bank");
            atmTransactionDTO.setPlaceOfAtm(atmDetails.getPlaceOfAtm());
//            atmTransactionDTO.setPlaceOfAtm("Nagpur cheda nagar");
            atmTransactionDTO.setRootIfscCode(atmDetails.getIfsc());
//            atmTransactionDTO.setRootIfscCode("IFBB6525");
            atmTransactionDTO.setEmail(atmDetails.getEmail());
//            atmTransactionDTO.setEmail("atm@gmail.com");

            atmTransactionDTO.setAmount(txn.getAmount());
            atmTransactionDTO.setTransactionDatetime(txn.getTransactionDate());
            atmTransactionDTO.setDisputedAmount(txn.getDisputeAmount());
            atmTransactionDTO.setPhoneNumber(request.getMobileNumber());
            atmTransactionDTO.setPanNumber(request.getPanNumber());
            atmTransactionDTO.setRootAccountNumber(request.getAccountNumber());
            atmTransactionDTO.setRootRrnTransactionId(request.getRrnTransactionId());
            atmTransactionDTO.setRootBankId(request.getBankCode());
            atmTransactionDTO.setRemarks(atmDetails.getRemarks());
            atmTransactionDTO.setRootEffectiveBalance(request.getBalance());
            atmTransactionDTO.setTxnType(txn.getTransactionType());
            atmTransactionDTO.setStatusCode(atmDetails.getRemarks());
            atmTransactionDTO.setTxnTypeId(5);
            atmTransactionDTO.setTxnType("Withdrawal through ATM");


            return atmTransactionDTO;
        }

        log.error("Returning Null As Transaction type is not equals to ATM :{}", txn.getTransactionType());
        return null;
    }
}
