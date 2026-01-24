package id.banking.coresimulation.service;

import id.banking.coresimulation.dto.DetailCustomerResponse;

public interface CustomerDetailsService {

    DetailCustomerResponse inquiryDetailCustomer(String cif);
}
