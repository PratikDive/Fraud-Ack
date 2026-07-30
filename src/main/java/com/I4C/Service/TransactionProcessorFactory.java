package com.I4C.Service;

import java.util.HashMap;
import java.util.Map;

import com.I4C.Dao.BaseTransactionDTO;
import com.I4C.Dao.TransactionProcessor;
import com.I4C.Repository.CbsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TransactionProcessorFactory {
    private final Map<String, TransactionProcessor<? extends BaseTransactionDTO>> processors = new HashMap<>();
//    private final PaymentServiceFactory paymentServiceFactory;


    @Autowired
    public TransactionProcessorFactory(
            PaymentServiceFactory paymentServiceFactory,
            MoneyTransferProcessor moneyTransferProcessor,
            WithdrawalThroughATMProcessor atmProcessor,
            PosProcessor posProcessor,
            ChequeProcessor chequeProcessor,
            AEPSProcessor aepsProcessor,
            LessThan500Processor lessThan500Processor
    ) {

        // Money transfer types

        processors.put("NEFT", moneyTransferProcessor);
        processors.put("RTGS", moneyTransferProcessor);
        processors.put("UPI", moneyTransferProcessor);
        processors.put("IMPS", moneyTransferProcessor);
        processors.put("MOB", moneyTransferProcessor);

        processors.put("ATM", atmProcessor);
        processors.put("POS", posProcessor);
        processors.put("CHQ", chequeProcessor);
        processors.put("AEPS", aepsProcessor);
        processors.put("LESS THAN 500", lessThan500Processor);

    }

    public TransactionProcessor<? extends BaseTransactionDTO> getProcessor(String type) {
        return processors.getOrDefault(type.toUpperCase(), new DefaultProcessor());
    }
}
