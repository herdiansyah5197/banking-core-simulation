package id.banking.coresimulation.controller;

import id.banking.coresimulation.dto.InquiryAccountRequest;
import id.banking.coresimulation.dto.InquiryAccountResponse;
import id.banking.coresimulation.repository.AccountDataRepository;
import id.banking.coresimulation.service.AccountDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/v1/gateway")
@RequiredArgsConstructor
public class AccountCustomerController {


    private AccountDataService accountDataService;


    @PostMapping("/inquiry-account")
    public Object inquiryAccountResponse(@RequestBody String account)  {
        InquiryAccountRequest inquiryAccountRequest = InquiryAccountRequest.builder()
                .accNum(account)
                .build();
        Object  response =  accountDataService.inquiryAccountRequest(inquiryAccountRequest);
        return ResponseEntity
                .ok(response);
    }
}
