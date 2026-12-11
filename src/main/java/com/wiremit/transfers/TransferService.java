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
    private static final BigDecimal MINIMUM_FEE = new BigDecimal("2.00");
    private static final BigDecimal FEE_RATE = new BigDecimal("0.03");

    private final CustomerRepository customerRepository;
    private final RecipientRepository recipientRepository;
    private final TransferRepository transferRepository;

    public TransferService(
            CustomerRepository customerRepository,
            RecipientRepository recipientRepository,
            TransferRepository transferRepository) {
        this.customerRepository = customerRepository;
        this.recipientRepository = recipientRepository;
        this.transferRepository = transferRepository;
    }

    @Transactional
    public Recipient createRecipient(String username, String displayName, String destinationRef) {
        Customer customer = findCustomer(username);
        return recipientRepository.save(new Recipient(customer, displayName, destinationRef));
    }

    @Transactional(readOnly = true)
    public List<Recipient> listRecipients(String username) {
        findCustomer(username);
        return recipientRepository.findAllByCustomer_Username(username);
    }

    @Transactional
    public Transfer createTransfer(String username, Long recipientId, BigDecimal amountUsd) {
        Customer customer = findCustomer(username);
        Recipient recipient = recipientRepository
                .findByIdAndCustomer_Username(recipientId, username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Saved recipient not found"));

        BigDecimal fee = amountUsd.multiply(FEE_RATE)
                .setScale(2, RoundingMode.HALF_UP)
                .max(MINIMUM_FEE);
        BigDecimal total = amountUsd.add(fee).setScale(2, RoundingMode.UNNECESSARY);

        return transferRepository.save(new Transfer(
                customer, recipient, amountUsd, fee, total));
    }

    private Customer findCustomer(String username) {
        return customerRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Authenticated customer is not registered"));
        }
}
