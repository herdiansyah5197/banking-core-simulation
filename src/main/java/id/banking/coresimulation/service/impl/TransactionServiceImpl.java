package id.banking.coresimulation.service.impl;

import id.banking.coresimulation.constant.TransactionStatus;
import id.banking.coresimulation.constant.TransferType;
import id.banking.coresimulation.dto.TransferRequest;
import id.banking.coresimulation.dto.TransferResponse;
import id.banking.coresimulation.entity.CustomerAccount;
import id.banking.coresimulation.entity.TransactionHistory;
import id.banking.coresimulation.exception.DataNotFoundException;
import id.banking.coresimulation.exception.GeneralException;
import id.banking.coresimulation.exception.InsufficientBalanceException;
import id.banking.coresimulation.repository.CustomerAccountRepository;
import id.banking.coresimulation.repository.TransactionHistoryRepository;
import id.banking.coresimulation.service.TransactionService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements TransactionService {

    private final CustomerAccountRepository  customerAccountRepository;
    private final TransactionHistoryRepository transactionHistory;

    @Override
    @Transactional
    public TransferResponse transferOnUs(TransferRequest transferRequest) {
        log.info("star transferOnUs");
        try{
            validateTransaction(transferRequest);

            CustomerAccount sender = customerAccountRepository
                    .findByAccountNumber(transferRequest.getSourceAccountNumber())
                    .get();

            CustomerAccount receiver = customerAccountRepository
                    .findByAccountNumber(transferRequest.getDestinationAccountNumber())
                    .get();

            sender.setBalance(sender.getBalance().subtract(transferRequest.getAmount()));
            receiver.setBalance(receiver.getBalance().add(transferRequest.getAmount()));

            customerAccountRepository.save(sender);
            customerAccountRepository.save(receiver);

            TransactionHistory debitHistory = constructDatabaseTransactionHistory(transferRequest,TransferType.DEBIT);
            TransactionHistory creditHistory = constructDatabaseTransactionHistory(transferRequest,TransferType.CREDIT);

            transactionHistory.saveAll(List.of(debitHistory, creditHistory));

            return TransferResponse.builder().success(true)
                    .amount(transferRequest.getAmount())
                    .remainingBalance(sender.getBalance())
                    .sourceAccountNumber(transferRequest.getSourceAccountNumber())
                    .destinationAccountNumber(transferRequest.getDestinationAccountNumber())
                    .build();

        }catch(DataNotFoundException e) {
            throw new DataNotFoundException(e.getMessage());
        }catch(InsufficientBalanceException e) {
            throw new InsufficientBalanceException(e.getMessage());
        }catch(Exception e) {
            log.error("error transaction : {}",e.getMessage());
            throw  new GeneralException(e.getMessage());
        }
    }

    @Override
    public void validateTransaction(TransferRequest transferRequest) {

        // 1. Validation request
        if (transferRequest == null) {
            throw new DataNotFoundException("Transfer request is null");
        }

        // 2.get source account
        CustomerAccount sourceAccount = customerAccountRepository
                .findByAccountNumber(transferRequest.getSourceAccountNumber())
                .orElseThrow(() -> new DataNotFoundException("Source account not found"));

        // 3. get destination account
        CustomerAccount destAccount = customerAccountRepository
                .findByAccountNumber(transferRequest.getDestinationAccountNumber())
                .orElseThrow(() -> new DataNotFoundException("Destination account not found"));

        transferRequest.setCustomerId(sourceAccount.getCustomerId());
        transferRequest.setCustomerIdDestination(sourceAccount.getCustomerId());
        // 4. validation balance
        if (sourceAccount.getBalance()
                .compareTo(transferRequest.getAmount().add(sourceAccount.getHoldBalance())) < 0) {
            throw new InsufficientBalanceException("Insufficient balance");
        }


    }

    @Override
    public TransactionHistory constructDatabaseTransactionHistory(TransferRequest transferRequest,
                                                                  TransferType  transferType) {
        TransactionHistory transactionHistory = new TransactionHistory();


        Long CustomerId = transferType.name().equalsIgnoreCase(TransferType.DEBIT.name())  ?
                transferRequest.getCustomerId() : transferRequest.getCustomerIdDestination();

        String referenceNo = UUID.randomUUID().toString();
        transactionHistory.setTrxStatus(TransactionStatus.SUCCESS.name());
        transactionHistory.setTrxType(transferType.name());
        transactionHistory.setTrxTime(new Date());
        transactionHistory.setReferenceNo(referenceNo);
        transactionHistory.setDescription(transferRequest.getDescription());
        transactionHistory.setAccountNumber(transferRequest.getSourceAccountNumber());
        transactionHistory.setAmount(transferRequest.getAmount());
        transactionHistory.setDestinationAccountNumber(transferRequest.getDestinationAccountNumber());
        transactionHistory.setDestinationAccountName(transferRequest.getDestinationName());
        transactionHistory.setCustomerId(CustomerId);
        return transactionHistory;
    }
}