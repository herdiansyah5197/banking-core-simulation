package id.banking.coresimulation.service.impl;

import id.banking.coresimulation.dto.InquiryAccountRequest;
import id.banking.coresimulation.repository.AccountDataRepository;
import id.banking.coresimulation.service.AccountDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountDataServiceImpl implements AccountDataService {

    private AccountDataRepository accountDataRepository;

    @Override
    public Object inquiryAccountRequest(InquiryAccountRequest inquiryAccountRequest) {
        return accountDataRepository.findAll();
    }
}
