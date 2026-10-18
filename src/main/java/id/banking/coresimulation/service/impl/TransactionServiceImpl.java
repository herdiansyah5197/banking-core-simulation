package id.banking.coresimulation.service.impl;

import id.banking.coresimulation.constant.TransactionStatus;
import id.banking.coresimulation.constant.TransactionType;
import id.banking.coresimulation.dto.*;
import id.banking.coresimulation.entity.CustomerAccount;
import id.banking.coresimulation.entity.TransactionHistory;
import id.banking.coresimulation.entity.TransferReceipt;
import id.banking.coresimulation.exception.*;
import id.banking.coresimulation.repository.*;
import id.banking.coresimulation.service.TransactionService;
import id.banking.coresimulation.util.DateUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("99999999999999999.99");
    private final CustomerAccountRepository customerAccountRepository;
    private final TransactionHistoryRepository transactionHistoryRepository;
    private final TransferReceiptRepository transferReceiptRepository;

    @Value("${banking.business-zone:Asia/Jakarta}")
    private String businessZone = "Asia/Jakarta";

    @Override
    @Transactional
    public TransferResponse transferOnUs(TransferRequest request) {
        validateRequest(request);
        // Always lock in account-number order, including opposite-direction transfers.
        Map<String, CustomerAccount> accounts = new HashMap<>();
        List.of(request.getSourceAccountNumber(), request.getDestinationAccountNumber()).stream()
                .sorted()
                .forEach(number -> accounts.put(number, customerAccountRepository.findByAccountNumberForUpdate(number)
                        .orElseThrow(() -> new DataNotFoundException("Account not found: " + number))));
        CustomerAccount sender = accounts.get(request.getSourceAccountNumber());
        CustomerAccount receiver = accounts.get(request.getDestinationAccountNumber());

        // The sender lock serializes concurrent retries with the same source/key.
        Optional<TransferReceipt> previous = transferReceiptRepository.findBySourceAccountNumberAndIdempotencyKey(
                request.getSourceAccountNumber(), request.getIdempotencyKey());
        if (previous.isPresent()) {
            TransferReceipt receipt = previous.get();
            if (!matches(receipt, request)) {
                throw new IdempotencyConflictException();
            }
            return response(receipt);
        }

        validateAccounts(sender, receiver, request.getAmount());
        sender.setBalance(sender.getBalance().subtract(request.getAmount()));
        receiver.setBalance(receiver.getBalance().add(request.getAmount()));
        Date now = new Date();
        sender.setModifiedDate(now);
        receiver.setModifiedDate(now);
        customerAccountRepository.saveAll(List.of(sender, receiver));

        String referenceNo = UUID.randomUUID().toString();
        transactionHistoryRepository.saveAll(List.of(
                history(request, sender.getCustomerId(), TransactionType.DEBIT, referenceNo, now),
                history(request, receiver.getCustomerId(), TransactionType.CREDIT, referenceNo, now)));

        TransferReceipt receipt = new TransferReceipt();
        receipt.setSourceAccountNumber(request.getSourceAccountNumber());
        receipt.setDestinationAccountNumber(request.getDestinationAccountNumber());
        receipt.setDestinationName(request.getDestinationName());
        receipt.setIdempotencyKey(request.getIdempotencyKey());
        receipt.setAmount(request.getAmount().setScale(2));
        receipt.setRemainingBalance(sender.getBalance());
        receipt.setReferenceNo(referenceNo);
        receipt.setDescription(description(request));
        transferReceiptRepository.save(receipt);
        return response(receipt);
    }

    private void validateRequest(TransferRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Transfer request is required");
        }
        BigDecimal amount = request.getAmount();
        if (amount == null || amount.signum() <= 0 || amount.compareTo(MAX_AMOUNT) > 0 || amount.scale() > 2) {
            throw new InvalidRequestException("Amount must be positive, at most 17 integer digits and 2 decimal places");
        }
        requireText(request.getSourceAccountNumber(), "Source account number", 50);
        requireText(request.getDestinationAccountNumber(), "Destination account number", 50);
        requireText(request.getDestinationName(), "Destination name", 100);
        requireText(request.getIdempotencyKey(), "Idempotency key", 64);
        if (request.getSourceAccountNumber().equals(request.getDestinationAccountNumber())) {
            throw new InvalidRequestException("Source and destination accounts must be different");
        }
        if (description(request).length() > 255) {
            throw new InvalidRequestException("Description must not exceed 255 characters");
        }
    }

    private void validateAccounts(CustomerAccount sender, CustomerAccount receiver, BigDecimal amount) {
        if (!Integer.valueOf(1).equals(sender.getAccountStatus())
                || !Integer.valueOf(1).equals(receiver.getAccountStatus())) {
            throw new InvalidRequestException("Both accounts must be active");
        }
        if (sender.getCurrency() == null || sender.getCurrency().isBlank()
                || !sender.getCurrency().equals(receiver.getCurrency())) {
            throw new InvalidRequestException("Accounts must use the same currency");
        }
        if (sender.getBalance() == null || sender.getHoldBalance() == null || receiver.getBalance() == null) {
            throw new GeneralException("Account balance is not configured");
        }
        if (sender.getBalance().subtract(sender.getHoldBalance()).compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient available balance");
        }
        if (receiver.getBalance().add(amount).compareTo(MAX_AMOUNT) > 0) {
            throw new InvalidRequestException("Destination balance would exceed the supported limit");
        }
    }

    private boolean matches(TransferReceipt receipt, TransferRequest request) {
        return receipt.getDestinationAccountNumber().equals(request.getDestinationAccountNumber())
                && receipt.getAmount().compareTo(request.getAmount()) == 0
                && receipt.getDestinationName().equals(request.getDestinationName())
                && receipt.getDescription().equals(description(request));
    }

    private String description(TransferRequest request) {
        return Objects.requireNonNullElse(request.getDescription(), "");
    }

    private TransferResponse response(TransferReceipt receipt) {
        return TransferResponse.builder().success(true)
                .sourceAccountNumber(receipt.getSourceAccountNumber())
                .destinationAccountNumber(receipt.getDestinationAccountNumber())
                .amount(receipt.getAmount()).remainingBalance(receipt.getRemainingBalance())
                .referenceNo(receipt.getReferenceNo()).build();
    }

    private TransactionHistory history(TransferRequest request, Long customerId, TransactionType type,
                                       String referenceNo, Date timestamp) {
        TransactionHistory history = new TransactionHistory();
        history.setTrxStatus(TransactionStatus.SUCCESS.name());
        history.setTrxType(type.name());
        history.setTrxTime(timestamp);
        history.setReferenceNo(referenceNo);
        history.setDescription(description(request));
        // Preserve srcAccount/destAccount semantics on both ledger entries.
        history.setAccountNumber(request.getSourceAccountNumber());
        history.setDestinationAccountNumber(request.getDestinationAccountNumber());
        history.setDestinationAccountName(request.getDestinationName());
        history.setAmount(request.getAmount());
        history.setCustomerId(customerId);
        return history;
    }

    @Override
    @Transactional(readOnly = true)
    public PagingBaseResponse<TransactionHistoryDto> lastHistoryTransactions(LastTransactionHistoryRequest request) {
        if (request == null) {
            throw new InvalidRequestException("History request is required");
        }
        PageRequest pageable = page(request);
        CustomerAccount account = account(request.getAccountNumber());
        Date fromDate = Date.from(ZonedDateTime.now(ZoneId.of(businessZone)).minusDays(30).toInstant());
        return pageResponse(transactionHistoryRepository.findLast30DaysByAccount(
                account.getAccountNumber(), fromDate, account.getCustomerId(), pageable));
    }

    @Override
    @Transactional(readOnly = true)
    public PagingBaseResponse<TransactionHistoryDto> filterHistoryTransactions(TransactionHistoryFilterRequest request) {
        if (request == null) {
            throw new InvalidRequestException("History request is required");
        }
        PageRequest pageable = page(request);
        LocalDate start = parseDate(request.getStartDate());
        LocalDate end = parseDate(request.getEndDate());
        if (end.isBefore(start)) {
            throw new InvalidRequestException("End date must be on or after start date");
        }
        ZoneId zone = ZoneId.of(businessZone);
        Date from = Date.from(start.atStartOfDay(zone).toInstant());
        Date until = Date.from(end.plusDays(1).atStartOfDay(zone).toInstant());
        CustomerAccount account = account(request.getAccountNumber());
        return pageResponse(transactionHistoryRepository.findByAccountAndDateRange(
                account.getAccountNumber(), account.getCustomerId(), from, until, pageable));
    }

    private LocalDate parseDate(String value) {
        try {
            if (value == null || !value.matches("\\d{4}-\\d{2}-\\d{2}")) {
                throw new InvalidRequestException("Dates must use yyyy-MM-dd");
            }
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new InvalidRequestException("Invalid calendar date; use yyyy-MM-dd");
        }
    }

    private CustomerAccount account(String number) {
        requireText(number, "Account number", 50);
        return customerAccountRepository.findByAccountNumber(number)
                .orElseThrow(() -> new DataNotFoundException("Account not found"));
    }

    private PageRequest page(PagingBaseRequest request) {
        if (request.getPage() < 0 || request.getSize() < 1 || request.getSize() > 100) {
            throw new InvalidRequestException("Page must be non-negative and size must be between 1 and 100");
        }
        return PageRequest.of(request.getPage(), request.getSize());
    }

    private void requireText(String value, String name, int maxLength) {
        if (value == null || value.isBlank() || value.length() > maxLength) {
            throw new InvalidRequestException(name + " is required and must not exceed " + maxLength + " characters");
        }
    }

    private PagingBaseResponse<TransactionHistoryDto> pageResponse(Page<TransactionHistory> page) {
        PagingBaseResponse<TransactionHistoryDto> response = new PagingBaseResponse<>();
        response.setData(page.getContent().stream().map(this::buildTransactionDto).toList());
        response.setSize(page.getSize());
        response.setTotalPages(page.getTotalPages());
        response.setPage(page.getNumber());
        return response;
    }

    private TransactionHistoryDto buildTransactionDto(TransactionHistory history) {
        return TransactionHistoryDto.builder()
                .dateTrx(DateUtil.convertDatetoString(history.getTrxTime(), null))
                .description(history.getDescription()).trxType(history.getTrxType())
                .srcAccount(history.getAccountNumber()).amount(history.getAmount())
                .trxStatus(history.getTrxStatus()).referenceNo(history.getReferenceNo())
                .destAccount(history.getDestinationAccountNumber()).build();
    }
}
