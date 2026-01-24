package id.banking.coresimulation.controller;

import id.banking.coresimulation.dto.TransferRequest;
import id.banking.coresimulation.dto.TransferResponse;
import id.banking.coresimulation.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/v1/gateway/transaction")
@RequiredArgsConstructor
@RestController
public class TransferController {



    private final TransactionService transactionService;

    @PostMapping("/transfer-on-us")
    public TransferResponse detailCustomer(@RequestBody @Valid TransferRequest request)  {
        return transactionService.transferOnUs(request);
    }

}
