package com.wiremit.transfers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TransferController {
    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping("/recipients")
    public RecipientResponse createRecipient(
            @Valid @RequestBody CreateRecipientRequest request,
            Authentication authentication) {
        Recipient recipient = transferService.createRecipient(
                authentication.getName(), request.displayName(), request.destinationRef());
        return new RecipientResponse(
                recipient.getId(), recipient.getDisplayName(), recipient.getDestinationRef());
    }

    @GetMapping("/recipients")
    public List<RecipientResponse> listRecipients(Authentication authentication) {
        return transferService.listRecipients(authentication.getName()).stream()
                .map(TransferController::toRecipientResponse)
                .toList();
    }

    @PostMapping("/transfers")
    public TransferResponse createTransfer(
            @Valid @RequestBody CreateTransferRequest request,
            Authentication authentication) {
        Transfer transfer = transferService.createTransfer(
                authentication.getName(), request.recipientId(), request.amountUsd());
        return toTransferResponse(transfer);
    }

    @GetMapping("/transfers")
    public List<TransferResponse> listTransfers(Authentication authentication) {
        return transferService.listTransfers(authentication.getName()).stream()
                .map(TransferController::toTransferResponse)
                .toList();
    }

    @GetMapping("/admin/customers")
    public List<CustomerResponse> listCustomers() {
        return transferService.listCustomers().stream()
                .map(customer -> new CustomerResponse(
                        customer.getId(), customer.getUsername(), customer.getDisplayName()))
                .toList();
    }

    @GetMapping("/admin/customers/{customerId}/recipients")
    public List<RecipientResponse> listCustomerRecipients(@PathVariable Long customerId) {
        return transferService.listRecipients(customerId).stream()
                .map(TransferController::toRecipientResponse)
                .toList();
    }

    @PostMapping("/admin/customers/{customerId}/recipients")
    public RecipientResponse createCustomerRecipient(
            @PathVariable Long customerId,
            @Valid @RequestBody CreateRecipientRequest request) {
        return toRecipientResponse(transferService.createRecipient(
                customerId, request.displayName(), request.destinationRef()));
    }

    @GetMapping("/admin/customers/{customerId}/transfers")
    public List<TransferResponse> listCustomerTransfers(@PathVariable Long customerId) {
        return transferService.listTransfers(customerId).stream()
                .map(TransferController::toTransferResponse)
                .toList();
    }

    @PostMapping("/admin/customers/{customerId}/transfers")
    public TransferResponse createCustomerTransfer(
            @PathVariable Long customerId,
            @Valid @RequestBody CreateTransferRequest request) {
        return toTransferResponse(transferService.createTransfer(
                customerId, request.recipientId(), request.amountUsd()));
    }

    public record CreateRecipientRequest(
            @NotBlank @Size(max = 100) String displayName,
            @NotBlank @Size(max = 200) String destinationRef) {
    }

    public record CreateTransferRequest(
            @NotNull Long recipientId,
            @NotNull
            @DecimalMin("10.00")
            @DecimalMax("1000.00")
            @Digits(integer = 4, fraction = 2)
            BigDecimal amountUsd) {
    }

    public record RecipientResponse(Long id, String displayName, String destinationRef) {
    }

    public record CustomerResponse(Long id, String username, String displayName) {
    }

    public record TransferResponse(
            Long id,
            Long customerId,
            Long recipientId,
            BigDecimal amountUsd,
            BigDecimal feeUsd,
            BigDecimal totalUsd,
            String currency,
            TransferStatus status,
            Instant createdAt) {
    }

    private static RecipientResponse toRecipientResponse(Recipient recipient) {
        return new RecipientResponse(
                recipient.getId(), recipient.getDisplayName(), recipient.getDestinationRef());
    }

    private static TransferResponse toTransferResponse(Transfer transfer) {
        return new TransferResponse(
                transfer.getId(),
                transfer.getCustomer().getId(),
                transfer.getRecipient().getId(),
                transfer.getAmountUsd(),
                transfer.getFeeUsd(),
                transfer.getTotalUsd(),
                "USD",
                transfer.getStatus(),
                transfer.getCreatedAt());
    }
}
