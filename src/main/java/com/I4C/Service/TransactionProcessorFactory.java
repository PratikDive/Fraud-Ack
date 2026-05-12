package com.I4C.Service;

import java.util.HashMap;
import java.util.Map;

import com.I4C.Dao.BaseTransactionDTO;
import com.I4C.Dao.TransactionProcessor;

public class TransactionProcessorFactory {
    private final Map<String, TransactionProcessor<? extends BaseTransactionDTO>> processors = new HashMap<>();
    private final PaymentServiceFactory paymentServiceFactory;


    public TransactionProcessorFactory(PaymentServiceFactory paymentServiceFactory) {
        this.paymentServiceFactory = paymentServiceFactory;

        // Money transfer types
        processors.put("NEFT", new MoneyTransferProcessor(paymentServiceFactory));
        processors.put("RTGS", new MoneyTransferProcessor(paymentServiceFactory));
        processors.put("UPI", new MoneyTransferProcessor(paymentServiceFactory));
        processors.put("IMPS", new MoneyTransferProcessor(paymentServiceFactory));
        processors.put("MOB", new MoneyTransferProcessor(paymentServiceFactory));

        // Other transaction types
        processors.put("ATM", new WithdrawalThroughATMProcessor(paymentServiceFactory));
        processors.put("POS", new PosProcessor());
        processors.put("CHQ", new ChequeProcessor());
        processors.put("AEPS", new AEPSProcessor());
    }

    public TransactionProcessor<? extends BaseTransactionDTO> getProcessor(String type) {
        return processors.getOrDefault(type.toUpperCase(), new DefaultProcessor());
    }
}
