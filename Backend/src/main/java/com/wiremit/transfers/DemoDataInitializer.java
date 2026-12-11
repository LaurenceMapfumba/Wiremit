package com.wiremit.transfers;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(2)
public class DemoDataInitializer implements ApplicationRunner {
    private final CustomerRepository customerRepository;
    private final RecipientRepository recipientRepository;
    private final TransferRepository transferRepository;
    private final SensitiveDataCrypto crypto;
    private final TransferFeeCalculator transferFeeCalculator;

    public DemoDataInitializer(
            CustomerRepository customerRepository,
            RecipientRepository recipientRepository,
            TransferRepository transferRepository,
            SensitiveDataCrypto crypto,
            TransferFeeCalculator transferFeeCalculator) {
        this.customerRepository = customerRepository;
        this.recipientRepository = recipientRepository;
        this.transferRepository = transferRepository;
        this.crypto = crypto;
        this.transferFeeCalculator = transferFeeCalculator;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (customerRepository.count() > 0) {
            return;
        }

        Customer avery = saveCustomer("customer1", "Avery Johnson");
        Customer jordan = saveCustomer("customer2", "Jordan Lee");
        Customer morgan = saveCustomer("customer3", "Morgan Patel");
        saveCustomer("customer4", "Casey Smith");

        Recipient riley = saveRecipient(avery, "Riley Johnson", "provider-token-avery-riley");
        Recipient taylor = saveRecipient(avery, "Taylor Brown", "provider-token-avery-taylor");
        Recipient sam = saveRecipient(jordan, "Sam Lee", "provider-token-jordan-sam");
        Recipient robin = saveRecipient(morgan, "Robin Patel", "provider-token-morgan-robin");
        Recipient jamie = saveRecipient(morgan, "Jamie Patel", "provider-token-morgan-jamie");

        Instant now = Instant.now();
        saveTransfer(avery, riley, "10.00", TransferStatus.PENDING, now.minus(Duration.ofHours(3)));
        saveTransfer(avery, taylor, "100.00", TransferStatus.PAID, now.minus(Duration.ofDays(2)));
        saveTransfer(avery, riley, "250.50", TransferStatus.FAILED, now.minus(Duration.ofDays(5)));
        saveTransfer(avery, taylor, "45.00", TransferStatus.CANCELLED, now.minus(Duration.ofDays(60)));
        saveTransfer(jordan, sam, "75.00", TransferStatus.PENDING, now.minus(Duration.ofMinutes(90)));
        saveTransfer(jordan, sam, "500.00", TransferStatus.PAID, now.minus(Duration.ofDays(1)));
        saveTransfer(jordan, sam, "20.00", TransferStatus.CANCELLED, now.minus(Duration.ofDays(90)));
        saveTransfer(morgan, robin, "1000.00", TransferStatus.PAID, now.minus(Duration.ofDays(10)));
        saveTransfer(morgan, jamie, "300.00", TransferStatus.PENDING, now.minus(Duration.ofMinutes(30)));
        saveTransfer(morgan, robin, "125.25", TransferStatus.FAILED, now.minus(Duration.ofDays(30)));
        saveTransfer(avery, riley, "80.00", TransferStatus.PENDING, now.minus(Duration.ofHours(6)));
        saveTransfer(avery, taylor, "150.00", TransferStatus.PAID, now.minus(Duration.ofDays(1)));
        saveTransfer(avery, riley, "225.50", TransferStatus.FAILED, now.minus(Duration.ofDays(4)));
        saveTransfer(avery, taylor, "45.00", TransferStatus.CANCELLED, now.minus(Duration.ofDays(6)));
        saveTransfer(avery, riley, "600.00", TransferStatus.PAID, now.minus(Duration.ofDays(8)));
        saveTransfer(avery, taylor, "32.50", TransferStatus.PENDING, now.minus(Duration.ofHours(12)));
    }

    private Customer saveCustomer(String username, String displayName) {
        return customerRepository.saveAndFlush(new Customer(username, displayName));
    }

    private Recipient saveRecipient(Customer customer, String displayName, String destinationRef) {
        return recipientRepository.saveAndFlush(new Recipient(
                customer, displayName, destinationRef, crypto.destinationRefHash(destinationRef)));
    }

    private void saveTransfer(
            Customer customer,
            Recipient recipient,
            String amountText,
            TransferStatus status,
            Instant createdAt) {
        BigDecimal amount = new BigDecimal(amountText);
        BigDecimal fee = transferFeeCalculator.calculateFee(amount);
        transferRepository.save(new Transfer(
                customer, recipient, amount, fee, amount.add(fee), status, createdAt));
    }
}
