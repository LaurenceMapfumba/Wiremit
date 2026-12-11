package com.wiremit.transfers;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TransferService {
    private final CustomerRepository customerRepository;
    private final RecipientRepository recipientRepository;
    private final TransferRepository transferRepository;
    private final TransferFeeCalculator transferFeeCalculator;
    private final SensitiveDataCrypto sensitiveDataCrypto;

    public TransferService(
            CustomerRepository customerRepository,
            RecipientRepository recipientRepository,
            TransferRepository transferRepository,
            TransferFeeCalculator transferFeeCalculator,
            SensitiveDataCrypto sensitiveDataCrypto) {
        this.customerRepository = customerRepository;
        this.recipientRepository = recipientRepository;
        this.transferRepository = transferRepository;
        this.transferFeeCalculator = transferFeeCalculator;
        this.sensitiveDataCrypto = sensitiveDataCrypto;
    }

    @Transactional
    public Recipient createRecipient(String username, String displayName, String destinationRef) {
        Customer customer = findCustomer(username);
        return recipientRepository.save(new Recipient(
                customer, displayName, destinationRef,
                sensitiveDataCrypto.destinationRefHash(destinationRef)));
    }

    @Transactional
    public Recipient createRecipient(Long customerId, String displayName, String destinationRef) {
        Customer customer = findCustomer(customerId);
        return recipientRepository.save(new Recipient(
                customer, displayName, destinationRef,
                sensitiveDataCrypto.destinationRefHash(destinationRef)));
    }

    @Transactional(readOnly = true)
    public List<Recipient> listRecipients(String username) {
        findCustomer(username);
        return recipientRepository.findAllByCustomer_Username(username);
    }

    @Transactional(readOnly = true)
    public List<Customer> listCustomers() {
        return customerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Recipient> listRecipients(Long customerId) {
        findCustomer(customerId);
        return recipientRepository.findAllByCustomer_Id(customerId);
    }

    @Transactional
    public Transfer createTransfer(String username, Long recipientId, BigDecimal amountUsd) {
        Customer customer = findCustomer(username);
        Recipient recipient = recipientRepository
                .findByIdAndCustomer_Username(recipientId, username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Saved recipient not found"));

        return createTransfer(customer, recipient, amountUsd);
    }

    @Transactional
    public Transfer createTransfer(Long customerId, Long recipientId, BigDecimal amountUsd) {
        Customer customer = findCustomer(customerId);
        Recipient recipient = recipientRepository
                .findByIdAndCustomer_Id(recipientId, customerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Saved recipient not found for customer"));
        return createTransfer(customer, recipient, amountUsd);
    }

    @Transactional
    public Transfer createTransferRequest(
            Long customerId, Long recipientId, BigDecimal amountUsd) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Customer does not exist"));
        Recipient recipient = recipientRepository
                .findByIdAndCustomer_Id(recipientId, customerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Recipient does not belong to this customer"));
        return createTransfer(customer, recipient, amountUsd);
    }

    @Transactional(readOnly = true)
    public List<Transfer> listTransfers(Long customerId) {
        findCustomer(customerId);
        return transferRepository.findAllByCustomer_IdOrderByCreatedAtDesc(customerId);
    }

    @Transactional(readOnly = true)
    public List<Transfer> listTransfers(String username) {
        findCustomer(username);
        return transferRepository.findAllByCustomer_UsernameOrderByCreatedAtDesc(username);
    }

    @Transactional(readOnly = true)
    public List<Transfer> listTransfers(Long customerId, TransferStatus status) {
        findCustomer(customerId);
        if (status == null) {
            return transferRepository.findAllByCustomer_IdOrderByCreatedAtDesc(customerId);
        }
        return transferRepository.findAllByCustomer_IdAndStatusOrderByCreatedAtDesc(
                customerId, status);
    }

    @Transactional(readOnly = true)
    public Optional<Transfer> findTransfer(Long transferId) {
        return transferRepository.findById(transferId);
    }

    @Transactional
    public Transfer cancelTransfer(Long transferId) {
        Transfer transfer = transferRepository.findByIdForUpdate(transferId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Transfer not found"));
        if (transfer.getStatus() != TransferStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Only pending transfers can be cancelled");
        }
        transfer.cancel();
        return transferRepository.save(transfer);
    }

    private Transfer createTransfer(
            Customer customer, Recipient recipient, BigDecimal amountUsd) {
        BigDecimal fee = transferFeeCalculator.calculateFee(amountUsd);
        BigDecimal total = amountUsd.add(fee).setScale(2, RoundingMode.UNNECESSARY);

        return transferRepository.save(new Transfer(
                customer, recipient, amountUsd, fee, total));
    }

    private Customer findCustomer(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer not found"));
    }

    private Customer findCustomer(String username) {
        return customerRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Authenticated customer is not registered"));
        }
}
