package id.banking.coresimulation.controller;

import id.banking.coresimulation.dto.BalanceCustomerResponse;
import id.banking.coresimulation.dto.DetailCustomerResponse;
import id.banking.coresimulation.service.CustomerAccountService;
import id.banking.coresimulation.service.CustomerDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/v1/gateway/account")
@RequiredArgsConstructor
@RestController
public class AccountCustomerController {


    private final CustomerDetailsService customerDetailsService;
    private final CustomerAccountService customerAccountService;

    @GetMapping("/inquiry-detail-customer")
    public DetailCustomerResponse detailCustomer(@RequestParam String cif)  {
        return customerDetailsService.inquiryDetailCustomer(cif);
    }

    @GetMapping("/inquiry-balance")
    public BalanceCustomerResponse inquiryBalance(@RequestParam String accountNumber)  {
        return customerAccountService.inquiryBalanceCustomer(accountNumber);
    }
}
