package id.banking.coresimulation.service.impl;

import id.banking.coresimulation.dto.BalanceCustomerResponse;
import id.banking.coresimulation.exception.DataNotFoundException;
import id.banking.coresimulation.exception.GeneralException;
import id.banking.coresimulation.repository.CustomerAccountRepository;
import id.banking.coresimulation.service.CustomerAccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerAccountServiceImpl implements CustomerAccountService {

    private final CustomerAccountRepository customerAccountRepository;


    @Override
    public BalanceCustomerResponse inquiryBalanceCustomer(String accountNo) {
        log.info("inquiryBalanceCustomer");
        try {
            return customerAccountRepository.inquiryBalance(accountNo)
                    .orElseThrow(() ->  new DataNotFoundException("account not found"));
        }catch(DataNotFoundException e) {
            throw new DataNotFoundException("Customer not found");
        }catch(Exception e) {
            log.error("error query : {}",e.getMessage());
            throw  new GeneralException(e.getMessage());
        }
    }
}