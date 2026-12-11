package com.wiremit.transfers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

class TransferEndpointsControllerTest {
    private MockMvc mockMvc;
    private StubTransferService transferService;
    private Transfer transfer;

    @BeforeEach
    void setUp() {
        transferService = new StubTransferService();
        transfer = newTransfer();
        JdbcTemplate jdbcTemplate = new JdbcTemplate() {
            @Override
            public <T> T queryForObject(String sql, Class<T> requiredType) {
                return requiredType.cast(1);
            }
        };
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new TransferEndpointsController(transferService, jdbcTemplate))
                .setControllerAdvice(new ApiExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void createsTransferAndReturnsCreatedStatus() throws Exception {
        mockMvc.perform(post("/transfers")
                        .contentType("application/json")
                        .content("""
                                {
                                  "customerId": 1,
                                  "recipientId": 2,
                                  "amount": 100.00
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.recipientId").value(2))
                .andExpect(jsonPath("$.amount").value(100.0))
                .andExpect(jsonPath("$.fee").value(3.0))
                .andExpect(jsonPath("$.total").value(103.0))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void rejectsTransferAmountBelowMinimumWithClearBadRequest() throws Exception {
        mockMvc.perform(post("/transfers")
                        .contentType("application/json")
                        .content("""
                                {
                                  "customerId": 1,
                                  "recipientId": 2,
                                  "amount": 9.99
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("amount must be at least 10.00"));

        org.junit.jupiter.api.Assertions.assertEquals(0, transferService.createCalls);
    }

    @Test
    void returnsNotFoundWhenTransferDoesNotExist() throws Exception {
        mockMvc.perform(get("/transfers/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void healthChecksDatabaseAndReturnsOk() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void healthReturnsServiceUnavailableWhenDatabaseCannotBeReached() throws Exception {
        JdbcTemplate unavailableDatabase = new JdbcTemplate() {
            @Override
            public <T> T queryForObject(String sql, Class<T> requiredType) {
                throw new DataAccessResourceFailureException("Database unavailable");
            }
        };
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        MockMvc unavailableDatabaseMockMvc = MockMvcBuilders
                .standaloneSetup(
                        new TransferEndpointsController(transferService, unavailableDatabase))
                .setControllerAdvice(new ApiExceptionHandler())
                .setValidator(validator)
                .build();

        unavailableDatabaseMockMvc.perform(get("/health"))
                .andExpect(status().isServiceUnavailable());
    }

    private Transfer newTransfer() {
        Customer customer = new Customer();
        Recipient recipient = new Recipient(customer, "Test recipient", "test-destination");
        return new Transfer(
                customer,
                recipient,
                new BigDecimal("100.00"),
                new BigDecimal("3.00"),
                new BigDecimal("103.00"));
    }

    private final class StubTransferService extends TransferService {
        private int createCalls;

        StubTransferService() {
            super(null, null, null, new TransferFeeCalculator(),
                    new SensitiveDataCrypto("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="));
        }

        @Override
        public Transfer createTransferRequest(
                Long customerId, Long recipientId, BigDecimal amountUsd) {
            createCalls++;
            return transfer;
        }

        @Override
        public Optional<Transfer> findTransfer(Long transferId) {
            return Optional.empty();
        }

        @Override
        public Transfer cancelTransfer(Long transferId) {
            return transfer;
        }

        @Override
        public List<Transfer> listTransfers(Long customerId, TransferStatus status) {
            return List.of(transfer);
        }
    }
}
