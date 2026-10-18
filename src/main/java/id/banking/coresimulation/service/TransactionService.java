package id.banking.coresimulation.service;

import id.banking.coresimulation.dto.*;

public interface TransactionService {
    TransferResponse transferOnUs(TransferRequest transferRequest);
    PagingBaseResponse<TransactionHistoryDto> lastHistoryTransactions(LastTransactionHistoryRequest transferRequest);
    PagingBaseResponse<TransactionHistoryDto> filterHistoryTransactions(TransactionHistoryFilterRequest transferRequest);
}
