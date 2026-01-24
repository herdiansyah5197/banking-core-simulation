package id.banking.coresimulation.service;

import id.banking.coresimulation.constant.TransactionType;
import id.banking.coresimulation.dto.*;
import id.banking.coresimulation.entity.TransactionHistory;

public interface TransactionService {
    TransferResponse transferOnUs(TransferRequest transferRequest);
    void validateTransaction(TransferRequest transferRequest);
    TransactionHistory constructDatabaseTransactionHistory(TransferRequest transferRequest,
                                                           TransactionType transactionType);
    PagingBaseResponse<TransactionHistoryDto> lastHistoryTransactions(LastTransactionHistoryRequest transferRequest);
    PagingBaseResponse<TransactionHistoryDto> filterHistoryTransactions(TransactionHistoryFilterRequest transferRequest);
}
