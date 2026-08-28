package com.payments.core.adapter.rest;

import com.payments.core.config.exception.DownstreamServiceException;
import com.payments.core.config.exception.InvalidDownstreamRequestException;
import com.payments.core.config.property.TransactionProperties;
import com.payments.core.domain.TransactionRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@DisplayName("TransactionRestAdapter")
class TransactionRestAdapterTest {

    private static final String URL = "http://transaction-service/api/v1/transactions";

    private MockRestServiceServer server;
    private TransactionRestAdapter adapter;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        server = MockRestServiceServer.createServer(restTemplate);

        TransactionProperties properties = new TransactionProperties();
        properties.setBaseUrl("http://transaction-service");
        properties.setGeneratePath("/api/v1/transactions");
        properties.setEntity("PAYMENT_PLATFORM");

        adapter = new TransactionRestAdapter(restTemplate, properties);
    }

    @Test
    @DisplayName("sends customer, amount and entity, and returns the transaction id")
    void shouldReturnTransactionId() {
        server.expect(requestTo(URL))
                .andExpect(jsonPath("$.customerId").value(4321))
                .andExpect(jsonPath("$.entity").value("PAYMENT_PLATFORM"))
                .andRespond(withSuccess("{\n" +
                                "    \"id\": \"\",\n" +
                                "    \"status\": 200,\n" +
                                "    \"resource\": \"/api/v1.0/clientes\",\n" +
                                "    \"data\": {\n" +
                                "        \"transactionId\": \"TRX-1\"\n" +
                                "    },\n" +
                                "    \"metadata\": {\n" +
                                "        \"X-B3-TraceId\": \"a681d2c40cbddc3c9eb3a0a01b67bfba\",\n" +
                                "        \"X-B3-SpanId\": \"9eb3a0a01b67bfba\"\n" +
                                "    }\n" +
                                "}",
                        MediaType.APPLICATION_JSON));

        assertEquals("TRX-1", adapter.generateTransactionId(request()));
        server.verify();
    }

    @Test
    @DisplayName("fails when the service returns an empty transaction id")
    void shouldFailOnEmptyTransactionId() {
        server.expect(requestTo(URL))
                .andRespond(withSuccess("{\"transactionId\":\"\"}", MediaType.APPLICATION_JSON));

        assertThrows(DownstreamServiceException.class,
                () -> adapter.generateTransactionId(request()));
    }

    @Test
    @DisplayName("fails when the service is unavailable")
    void shouldFailOnServerError() {
        server.expect(requestTo(URL))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        assertThrows(DownstreamServiceException.class,
                () -> adapter.generateTransactionId(request()));
    }

    @Test
    @DisplayName("fails when the service rejects the request as malformed")
    void shouldFailOnBadRequest() {
        server.expect(requestTo(URL))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST));

        assertThrows(InvalidDownstreamRequestException.class,
                () -> adapter.generateTransactionId(request()));
    }

    private TransactionRequest request() {
        return TransactionRequest.builder()
                .customerId(4321L)
                .amount(new BigDecimal("15990.00"))
                .entity("PAYMENT_PLATFORM")
                .build();
    }
}
