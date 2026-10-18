package id.banking.coresimulation.controller;

import id.banking.coresimulation.dto.*;
import id.banking.coresimulation.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/v1/gateway/transaction")
@RequiredArgsConstructor
@RestController
public class TransactionController {



    private final TransactionService transactionService;

    @PostMapping("/transfer-on-us")
    public TransferResponse detailCustomer(@RequestBody @Valid TransferRequest request)  {
        return transactionService.transferOnUs(request);
    }

    @PostMapping("/last-history")
    public PagingBaseResponse<TransactionHistoryDto> lastHistory(@RequestBody @Valid LastTransactionHistoryRequest request)  {
        return transactionService.lastHistoryTransactions(request);
    }

    @PostMapping("/filter-history")
    public PagingBaseResponse<TransactionHistoryDto> filterHistory(@RequestBody @Valid TransactionHistoryFilterRequest request)  {
        return transactionService.filterHistoryTransactions(request);
    }

}
