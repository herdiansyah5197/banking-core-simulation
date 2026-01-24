package id.banking.coresimulation.service;

import id.banking.coresimulation.dto.BalanceCustomerResponse;
import id.banking.coresimulation.dto.DetailCustomerResponse;

public interface CustomerAccountService {
    BalanceCustomerResponse inquiryBalanceCustomer(String accountNo);
}
