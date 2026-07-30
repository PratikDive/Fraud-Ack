package com.I4C.Service;

import com.I4C.Dao.PaymentService;
import com.I4C.Dao.TransactionProcessor;
import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Dto.POSTransactionDTO;
import com.I4C.Dto.TransactionDTO;
import com.I4C.Dto.TransactionResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class PosProcessor implements TransactionProcessor<POSTransactionDTO> {

    private final PaymentServiceFactory paymentServiceFactory;

    @Override
    public POSTransactionDTO process(String token, DisputeRequestDTO request, TransactionDTO txn) {
        if ("POS".equalsIgnoreCase(txn.getTransactionType())) {

            PaymentService service =
                    paymentServiceFactory.getService(txn.getTransactionType());

            TransactionResponseDTO posDetails =
                    service.fetchAccountAndIfsc(token, txn, request);

            POSTransactionDTO posTransactionDTO = new POSTransactionDTO();

            // POS-specific fields
            posTransactionDTO.setMid(posDetails.getMid());
            posTransactionDTO.setTid(posDetails.getTid());
            posTransactionDTO.setApprovalCode(posDetails.getApproval_code());
            posTransactionDTO.setMerchantName(posDetails.getMerchant_name());
            posTransactionDTO.setPosTransactionId(
                    posDetails.getPos_transaction_id()
            );

            // Transaction fields
            posTransactionDTO.setAmount(txn.getAmount());
            posTransactionDTO.setTransactionDatetime(
                    txn.getTransactionDate()
            );
            posTransactionDTO.setDisputedAmount(txn.getDisputeAmount());

            // Request fields
            posTransactionDTO.setPhoneNumber(request.getMobileNumber());
            posTransactionDTO.setPanNumber(request.getPanNumber());
            posTransactionDTO.setRootAccountNumber(
                    request.getAccountNumber()
            );
            posTransactionDTO.setRootRrnTransactionId(
                    request.getRrnTransactionId()
            );
            posTransactionDTO.setRootBankId(request.getBankCode());
            posTransactionDTO.setRootEffectiveBalance(
                    request.getBalance()
            );

            // Response fields
            posTransactionDTO.setRemarks(posDetails.getRemarks());
            posTransactionDTO.setRootIfscCode(posDetails.getIfsc());
            posTransactionDTO.setEmail(posDetails.getEmail());

            // POS transaction constants
            posTransactionDTO.setTxnType("Withdrawal through POS");
            posTransactionDTO.setTxnTypeId(11);

            // Use the actual status code returned by the service
            posTransactionDTO.setStatusCode("00");

            return posTransactionDTO;
        }
        log.error("Returning Null As Transaction type is not equals to POS :{}", txn.getTransactionType());
        return null;
    }
}