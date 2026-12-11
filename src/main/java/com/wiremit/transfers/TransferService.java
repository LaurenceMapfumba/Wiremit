package com.wiremit.transfers;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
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

    public TransferService(
            CustomerRepository customerRepository,
            RecipientRepository recipientRepository,
            TransferRepository transferRepository,
            TransferFeeCalculator transferFeeCalculator) {
        this.customerRepository = customerRepository;
        this.recipientRepository = recipientRepository;
        this.transferRepository = transferRepository;
        this.transferFeeCalculator = transferFeeCalculator;
    }

    @Transactional
    public Recipient createRecipient(String username, String displayName, String destinationRef) {
        Customer customer = findCustomer(username);
        return recipientRepository.save(new Recipient(customer, displayName, destinationRef));
    }

    @Transactional
    public Recipient createRecipient(Long customerId, String displayName, String destinationRef) {
        Customer customer = findCustomer(customerId);
        return recipientRepository.save(new Recipient(customer, displayName, destinationRef));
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

    @Transactional(readOnly = true)
    public List<Transfer> listTransfers(Long customerId) {
        findCustomer(customerId);
        return transferRepository.findAllByCustomer_Id(customerId);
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
