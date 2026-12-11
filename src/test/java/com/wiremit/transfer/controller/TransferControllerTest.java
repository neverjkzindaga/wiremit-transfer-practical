package com.wiremit.transfer.controller;

import com.wiremit.transfer.dto.request.CreateTransferRequest;
import com.wiremit.transfer.dto.response.TransferResponse;
import com.wiremit.transfer.enums.TransferStatus;
import com.wiremit.transfer.exception.ApiException;
import com.wiremit.transfer.exception.ApiExceptionHandler;
import com.wiremit.transfer.service.TransferService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Exercises the HTTP controller without starting PostgreSQL. */
class TransferControllerTest {

    private static final UUID TRANSFER_ID = UUID.fromString("30000000-0000-4000-8000-000000000001");
    private static final UUID CUSTOMER_ID = UUID.fromString("10000000-0000-4000-8000-000000000001");
    private static final UUID RECIPIENT_ID = UUID.fromString("20000000-0000-4000-8000-000000000001");

    private final LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
    private MockMvc mockMvc;

    /** Builds a controller with a small fake service, avoiding a database in these tests. */
    @BeforeEach
    void setUp() {
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new TransferController(new StubTransferService()))
                .setControllerAdvice(new ApiExceptionHandler())
                .setValidator(validator)
                .build();
    }

    /** Releases validator resources created for this test instance. */
    @AfterEach
    void tearDown() {
        validator.close();
    }

    /** Checks status, calculated totals, response body, and the Location header. */
    @Test
    void createsATransferAndReturnsItsLocation() throws Exception {
        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId":"%s","recipientId":"%s","amount":100.00}
                                """.formatted(CUSTOMER_ID, RECIPIENT_ID)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(TRANSFER_ID.toString()))
                .andExpect(jsonPath("$.fee").value(3.00))
                .andExpect(jsonPath("$.total").value(103.00))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                        .string("Location", "/transfers/" + TRANSFER_ID));
    }

    /** Checks that an existing transfer can be fetched by ID. */
    @Test
    void getsAnExistingTransfer() throws Exception {
        mockMvc.perform(get("/transfers/{transferId}", TRANSFER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TRANSFER_ID.toString()))
                .andExpect(jsonPath("$.customerId").value(CUSTOMER_ID.toString()));
    }

    /** Checks that bean validation rejects an amount below the allowed minimum. */
    @Test
    void rejectsAnAmountBelowTheMinimum() throws Exception {
        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId":"%s","recipientId":"%s","amount":9.99}
                                """.formatted(CUSTOMER_ID, RECIPIENT_ID)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Amount must be at least USD 10.00."));
    }

    /** Minimal fake used to isolate request mapping and validation behavior. */
    private static final class StubTransferService implements TransferService {

        /** Returns one stable response so HTTP tests do not need persistence. */
        private TransferResponse response() {
            return new TransferResponse(
                    TRANSFER_ID,
                    CUSTOMER_ID,
                    RECIPIENT_ID,
                    new BigDecimal("100.00"),
                    new BigDecimal("3.00"),
                    new BigDecimal("103.00"),
                    "USD",
                    TransferStatus.PENDING,
                    null,
                    null
            );
        }

        /** Returns the same sample response for a valid create request. */
        @Override
        public TransferResponse create(CreateTransferRequest request) {
            return response();
        }

        /** Finds the sample transfer or reproduces the service's not-found case. */
        @Override
        public TransferResponse find(UUID transferId) {
            if (!TRANSFER_ID.equals(transferId)) {
                throw new ApiException(HttpStatus.NOT_FOUND, "Transfer was not found.");
            }
            return response();
        }

        /** Returns the sample response for the test cancellation route. */
        @Override
        public TransferResponse cancel(UUID transferId) {
            return response();
        }

        /** Returns an empty list because history filtering is covered by repository queries. */
        @Override
        public List<TransferResponse> findCustomerTransfers(UUID customerId, TransferStatus status) {
            return List.of();
        }
    }
}
