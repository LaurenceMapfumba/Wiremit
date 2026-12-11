package com.wiremit.transfers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class TransferEndpointsController {
    private final TransferService transferService;
    private final JdbcTemplate jdbcTemplate;

    public TransferEndpointsController(TransferService transferService, JdbcTemplate jdbcTemplate) {
        this.transferService = transferService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/health")
    public HealthResponse health() {
        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return new HealthResponse("ok");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Database is unavailable");
        }
    }

    @PostMapping("/transfers")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.CREATED)
    public TransferResponse createTransfer(@Valid @RequestBody CreateTransferRequest request) {
        Transfer transfer = transferService.createTransferRequest(
                request.customerId(), request.recipientId(), request.amount());
        return toResponse(transfer, request.customerId(), request.recipientId());
    }

    @GetMapping("/transfers/{id}")
    public TransferResponse getTransfer(@PathVariable Long id) {
        Transfer transfer = transferService.findTransfer(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Transfer not found"));
        return toResponse(transfer);
    }

    @PatchMapping("/transfers/{id}/cancel")
    public TransferResponse cancelTransfer(@PathVariable Long id) {
        return toResponse(transferService.cancelTransfer(id));
    }

    @GetMapping("/customers/{id}/transfers")
    public List<TransferResponse> listCustomerTransfers(
            @PathVariable Long id,
            @RequestParam(required = false) TransferStatus status) {
        return transferService.listTransfers(id, status).stream()
                .map(TransferEndpointsController::toResponse)
                .toList();
    }

    public record HealthResponse(String status) {
    }

    public record CreateTransferRequest(
            @NotNull(message = "customerId is required") Long customerId,
            @NotNull(message = "recipientId is required") Long recipientId,
            @NotNull(message = "amount is required")
            @DecimalMin(value = "10.00", message = "amount must be at least 10.00")
            @DecimalMax(value = "1000.00", message = "amount must not exceed 1000.00")
            @Digits(integer = 4, fraction = 2, message = "amount must have at most 2 decimal places")
            BigDecimal amount) {
    }

    public record TransferResponse(
            Long id,
            Long customerId,
            Long recipientId,
            BigDecimal amount,
            BigDecimal fee,
            BigDecimal total,
            TransferStatus status,
            Instant createdAt) {
    }

    private static TransferResponse toResponse(Transfer transfer) {
        return new TransferResponse(
                transfer.getId(),
                transfer.getCustomer().getId(),
                transfer.getRecipient().getId(),
                transfer.getAmountUsd(),
                transfer.getFeeUsd(),
                transfer.getTotalUsd(),
                transfer.getStatus(),
                transfer.getCreatedAt());
    }

    private static TransferResponse toResponse(
            Transfer transfer, Long customerId, Long recipientId) {
        return new TransferResponse(
                transfer.getId(),
                customerId,
                recipientId,
                transfer.getAmountUsd(),
                transfer.getFeeUsd(),
                transfer.getTotalUsd(),
                transfer.getStatus(),
                transfer.getCreatedAt());
    }
}
