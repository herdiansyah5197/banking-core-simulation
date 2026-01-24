package id.banking.coresimulation.service;

import id.banking.coresimulation.constant.TransferType;
import id.banking.coresimulation.dto.TransferRequest;
import id.banking.coresimulation.dto.TransferResponse;
import id.banking.coresimulation.entity.TransactionHistory;

public interface TransactionService {
    TransferResponse transferOnUs(TransferRequest transferRequest);
    void validateTransaction(TransferRequest transferRequest);
    TransactionHistory constructDatabaseTransactionHistory(TransferRequest transferRequest,
                                                           TransferType transferType);
}
