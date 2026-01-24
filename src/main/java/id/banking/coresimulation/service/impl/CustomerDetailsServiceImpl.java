package id.banking.coresimulation.service.impl;

import id.banking.coresimulation.dto.BalanceCustomerResponse;
import id.banking.coresimulation.dto.DetailCustomerResponse;
import id.banking.coresimulation.exception.DataNotFoundException;
import id.banking.coresimulation.exception.GeneralException;
import id.banking.coresimulation.repository.CustomerAccountRepository;
import id.banking.coresimulation.repository.CustomerDetailRepository;
import id.banking.coresimulation.service.CustomerDetailsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerDetailsServiceImpl implements CustomerDetailsService {

    private final CustomerDetailRepository customerDetailRepository;


    @Override
    public DetailCustomerResponse inquiryDetailCustomer(String cif) {
        log.info("inquiryDetailCustomer");
        try {
            DetailCustomerResponse detailCustomer = customerDetailRepository.findCustomerAccountByCif(cif)
                    .orElseThrow(() -> new DataNotFoundException("Customer not found"));
            List<String> accounts = customerDetailRepository.findAccounts(cif);
            detailCustomer.setAccountNumbers(accounts.toArray(new String[0]));
            return detailCustomer;
        }catch(DataNotFoundException e) {
            throw new DataNotFoundException("Customer not found");
        }catch(Exception e) {
            log.error("error query : {}",e.getMessage());
            throw  new GeneralException(e.getMessage());
        }
    }
}