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
            atmTransactionDTO.setPlaceOfAtm(atmDetails.getPlaceOfAtm());
            atmTransactionDTO.setRootIfscCode(atmDetails.getIfsc());
            atmTransactionDTO.setEmail(atmDetails.getEmail());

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
            atmTransactionDTO.setStatusCode("00");
            atmTransactionDTO.setTxnTypeId(5);
            atmTransactionDTO.setTxnType("Withdrawal through ATM");


            return atmTransactionDTO;
        }

        log.error("Returning Null As Transaction type is not equals to ATM :{}", txn.getTransactionType());
        return null;
    }
}
