package com.I4C.Configuration;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.I4C.Dto.BankTransaction;
import com.I4C.Dto.ErrorTransactionDTO;
import com.I4C.Dto.HoldTransactionDTO;
import com.I4C.Dto.MoneyTransferDTO;

@Configuration
public class ModelMapperConfig {
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();

        // Example: HoldTransactionDTO → BankTransaction
        mapper.typeMap(HoldTransactionDTO.class, BankTransaction.class).addMappings(m -> {
            m.map(HoldTransactionDTO::getRootRrnTransactionId, BankTransaction::setRootRrnTransactionId);
            m.map(HoldTransactionDTO::getTxnTypeId, BankTransaction::setTxnTypeId);
            m.map(HoldTransactionDTO::getTxnType, BankTransaction::setTxnType);
            m.map(HoldTransactionDTO::getStatusCode, BankTransaction::setStatusCode);
            m.map(HoldTransactionDTO::getTransactionDatetime, BankTransaction::setTransactionDatetime);
            m.map(src -> BigDecimal.valueOf(src.getAmount()), BankTransaction::setAmount);
            m.map(src -> BigDecimal.valueOf(src.getDisputedAmount()), BankTransaction::setDisputedAmount);
            m.map(HoldTransactionDTO::getRemarks, BankTransaction::setRemarks);
            m.map(src -> BigDecimal.valueOf(src.getRootEffectiveBalance()), BankTransaction::setRootEffectiveBalance);
            m.map(HoldTransactionDTO::getRootAccountNumber, BankTransaction::setRootAccountNumber);
            m.map(HoldTransactionDTO::getRootBankId, BankTransaction::setRootBankId);
            m.map(HoldTransactionDTO::getIfscCode, BankTransaction::setIfscCode);
            m.map(HoldTransactionDTO::getRootIfscCode, BankTransaction::setRootIfscCode);
            m.map(HoldTransactionDTO::getPhoneNumber, BankTransaction::setPhoneNumber);
            m.map(HoldTransactionDTO::getEmail, BankTransaction::setEmail);
            m.map(HoldTransactionDTO::getPanNumber, BankTransaction::setPanNumber);
            m.map(HoldTransactionDTO::getCbsCustNum, BankTransaction::setCbsCustNum);
            m.map(src -> LocalDateTime.now(), BankTransaction::setLastUpdatedTime);
            m.map(HoldTransactionDTO::getType, BankTransaction::setType);

        });

        // Example: MoneyTransferDTO → BankTransaction
        mapper.typeMap(MoneyTransferDTO.class, BankTransaction.class).addMappings(m -> {
            m.map(MoneyTransferDTO::getRootRrnTransactionId, BankTransaction::setRootRrnTransactionId);
            m.map(MoneyTransferDTO::getRrnTransactionId, BankTransaction::setRrnTransactionId);
            m.map(MoneyTransferDTO::getTxnTypeId, BankTransaction::setTxnTypeId);
            m.map(MoneyTransferDTO::getTxnType, BankTransaction::setTxnType);
            m.map(MoneyTransferDTO::getStatusCode, BankTransaction::setStatusCode);
            m.map(MoneyTransferDTO::getTransactionDatetime, BankTransaction::setTransactionDatetime);
            m.map(src -> BigDecimal.valueOf(src.getAmount()), BankTransaction::setAmount);
            m.map(src -> BigDecimal.valueOf(src.getDisputedAmount()), BankTransaction::setDisputedAmount);
            m.map(MoneyTransferDTO::getRemarks, BankTransaction::setRemarks);
            m.map(src -> BigDecimal.valueOf(src.getRootEffectiveBalance()), BankTransaction::setRootEffectiveBalance);
            m.map(MoneyTransferDTO::getRootAccountNumber, BankTransaction::setRootAccountNumber);
            m.map(MoneyTransferDTO::getRootBankId, BankTransaction::setRootBankId);
            m.map(MoneyTransferDTO::getIfscCode, BankTransaction::setIfscCode);
            m.map(MoneyTransferDTO::getRootIfscCode, BankTransaction::setRootIfscCode);
            m.map(MoneyTransferDTO::getPhoneNumber, BankTransaction::setPhoneNumber);
            m.map(MoneyTransferDTO::getEmail, BankTransaction::setEmail);
            m.map(MoneyTransferDTO::getPanNumber, BankTransaction::setPanNumber);
            m.map(MoneyTransferDTO::getPayeeBank, BankTransaction::setPayeeBank);
            m.map(MoneyTransferDTO::getPayeeBankCode, BankTransaction::setPayeeBankCode);
            m.map(MoneyTransferDTO::getPayeeAccountNumber, BankTransaction::setPayeeAccountNumber);
            m.map(src -> LocalDateTime.now(), BankTransaction::setLastUpdatedTime);
            m.map(MoneyTransferDTO::getType, BankTransaction::setType);
        });
        
        mapper.typeMap(ErrorTransactionDTO.class, BankTransaction.class).addMappings(m -> {
            m.map(ErrorTransactionDTO::getRootRrnTransactionId, BankTransaction::setRootRrnTransactionId);
            m.map(ErrorTransactionDTO::getRootBankid, BankTransaction::setRootBankId);
            m.map(ErrorTransactionDTO::getRootAccountNumber, BankTransaction::setRootAccountNumber);
            m.map(ErrorTransactionDTO::getAmount, BankTransaction::setAmount);
            m.map(ErrorTransactionDTO::getTransactionDatetime, BankTransaction::setTransactionDatetime);
            m.map(ErrorTransactionDTO::getDisputedAmount, BankTransaction::setDisputedAmount);
            m.map(ErrorTransactionDTO::getRemarks, BankTransaction::setRemarks);
            m.map(ErrorTransactionDTO::getStatusCode, BankTransaction::setStatusCode);
            m.map(src -> LocalDateTime.now(), BankTransaction::setLastUpdatedTime);
            m.map(src -> "Exception", BankTransaction::setTxnType);
            m.map(src -> "Exception", BankTransaction::setType);
        });


        return mapper;
    }
}
