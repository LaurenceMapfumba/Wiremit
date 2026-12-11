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
                .map(recipient -> new RecipientResponse(
                        recipient.getId(), recipient.getDisplayName(), recipient.getDestinationRef()))
                .toList();
    }

    @PostMapping("/transfers")
    public TransferResponse createTransfer(
            @Valid @RequestBody CreateTransferRequest request,
            Authentication authentication) {
        Transfer transfer = transferService.createTransfer(
                authentication.getName(), request.recipientId(), request.amountUsd());
        return new TransferResponse(
                transfer.getId(),
                transfer.getRecipient().getId(),
                transfer.getAmountUsd(),
                transfer.getFeeUsd(),
                transfer.getTotalUsd(),
                "USD",
                transfer.getCreatedAt());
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

    public record TransferResponse(
            Long id,
            Long recipientId,
            BigDecimal amountUsd,
            BigDecimal feeUsd,
            BigDecimal totalUsd,
            String currency,
            Instant createdAt) {
    }
}
