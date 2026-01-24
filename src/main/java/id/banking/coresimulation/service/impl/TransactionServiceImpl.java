package id.banking.coresimulation.service.impl;

import id.banking.coresimulation.constant.TransactionStatus;
import id.banking.coresimulation.constant.TransactionType;
import id.banking.coresimulation.dto.*;
import id.banking.coresimulation.entity.CustomerAccount;
import id.banking.coresimulation.entity.TransactionHistory;
import id.banking.coresimulation.exception.DataNotFoundException;
import id.banking.coresimulation.exception.GeneralException;
import id.banking.coresimulation.exception.InsufficientBalanceException;
import id.banking.coresimulation.repository.CustomerAccountRepository;
import id.banking.coresimulation.repository.TransactionHistoryRepository;
import id.banking.coresimulation.service.TransactionService;
import id.banking.coresimulation.util.DateUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements TransactionService {

    private final CustomerAccountRepository  customerAccountRepository;
    private final TransactionHistoryRepository transactionHistoryRepository;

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

            TransactionHistory debitHistory = constructDatabaseTransactionHistory(transferRequest, TransactionType.DEBIT);
            TransactionHistory creditHistory = constructDatabaseTransactionHistory(transferRequest, TransactionType.CREDIT);

            transactionHistoryRepository.saveAll(List.of(debitHistory, creditHistory));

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
        transferRequest.setCustomerIdDestination(destAccount.getCustomerId());
        // 4. validation balance
        if (sourceAccount.getBalance()
                .compareTo(transferRequest.getAmount().add(sourceAccount.getHoldBalance())) < 0) {
            throw new InsufficientBalanceException("Insufficient balance");
        }
    }

    @Override
    public TransactionHistory constructDatabaseTransactionHistory(TransferRequest transferRequest,
                                                                  TransactionType transactionType) {
        TransactionHistory transactionHistory = new TransactionHistory();


        Long CustomerId = transactionType.name().equalsIgnoreCase(TransactionType.DEBIT.name())  ?
                transferRequest.getCustomerId() : transferRequest.getCustomerIdDestination();

        String referenceNo = UUID.randomUUID().toString();
        transactionHistory.setTrxStatus(TransactionStatus.SUCCESS.name());
        transactionHistory.setTrxType(transactionType.name());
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

    @Override
    public PagingBaseResponse<TransactionHistoryDto> lastHistoryTransactions(LastTransactionHistoryRequest transferRequest) {
        log.info("star last transactionHistory");
        try {
            PagingBaseResponse<TransactionHistoryDto>  response = new PagingBaseResponse<>();
            List<TransactionHistoryDto> data = new ArrayList<>();
            Optional<CustomerAccount> customerAccount = customerAccountRepository.findByAccountNumber(transferRequest.getAccountNumber());
            customerAccount.orElseThrow(() -> new DataNotFoundException("Account not found"));

            LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
            Date fromDate = Date.from(thirtyDaysAgo.atZone(ZoneId.systemDefault()).toInstant());
            PageRequest pageable = PageRequest.of(transferRequest.getPage(), transferRequest.getSize(),
                    Sort.by(Sort.Direction.DESC,
                            "trxTime"));

            Page<TransactionHistory> transactionHistories = transactionHistoryRepository.findLast30DaysByAccount(
                    customerAccount.get().getAccountNumber(),
                    fromDate,
                    customerAccount.get().getCustomerId(),pageable
            );

            transactionHistories.stream()
                    .forEach(trxHistory ->
                            data.add(buildTransactionDto(trxHistory)));

            response.setData(data);
            response.setSize(transactionHistories.getSize());
            response.setTotalPages(transactionHistories.getTotalPages());
            response.setPage(transactionHistories.getNumber());
            return response;

        }catch(DataNotFoundException e) {
            throw new DataNotFoundException(e.getMessage());
        }catch(Exception e) {
            log.error("error last transaction history : {}",e.getMessage());
            throw new GeneralException(e.getMessage());
        }
    }

    @Override
    public PagingBaseResponse<TransactionHistoryDto> filterHistoryTransactions(TransactionHistoryFilterRequest request) {
        log.info("star filterHistoryTransactions");
        try {
            PagingBaseResponse<TransactionHistoryDto>  response = new PagingBaseResponse<>();
            List<TransactionHistoryDto> data = new ArrayList<>();
            Optional<CustomerAccount> customerAccount = customerAccountRepository.findByAccountNumber(request.getAccountNumber());
            customerAccount.orElseThrow(() -> new DataNotFoundException("Account not found"));

            Date startDate = DateUtil.convertStringToDate(request.getStartDate(),"yyyy-MM-dd");
            Date endDate = DateUtil.convertStringToDate(request.getEndDate(),"yyyy-MM-dd");

            PageRequest pageable = PageRequest.of(request.getPage(), request.getSize(),
                    Sort.by(Sort.Direction.DESC,
                            "trxTime"));

            Page<TransactionHistory> transactionHistories = transactionHistoryRepository.findByAccountAndDateRange(
                    customerAccount.get().getAccountNumber(),
                    customerAccount.get().getCustomerId(),
                    startDate,
                    endDate,
                    pageable
            );

            transactionHistories.stream()
                    .forEach(trxHistory ->
                            data.add(buildTransactionDto(trxHistory)));

            response.setData(data);
            response.setSize(transactionHistories.getSize());
            response.setTotalPages(transactionHistories.getTotalPages());
            response.setPage(transactionHistories.getNumber());
            return response;

        }catch(DataNotFoundException e) {
            throw new DataNotFoundException(e.getMessage());
        }catch(Exception e) {
            log.error("error transaction history filter: {}",e.getMessage());
            throw new GeneralException(e.getMessage());
        }
    }

    public TransactionHistoryDto buildTransactionDto(TransactionHistory trxHistory) {
        return TransactionHistoryDto.builder()
                .dateTrx(DateUtil.convertDatetoString(trxHistory.getTrxTime(),null))
                .description(trxHistory.getDescription())
                .trxType(trxHistory.getTrxType())
                .srcAccount(trxHistory.getAccountNumber())
                .amount(trxHistory.getAmount())
                .trxStatus(trxHistory.getTrxStatus())
                .referenceNo(trxHistory.getReferenceNo())
                .destAccount(trxHistory.getDestinationAccountNumber())
                .build();
    }
}