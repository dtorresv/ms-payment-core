package com.payments.core.adapter.rest;

import com.payments.core.config.exception.DownstreamServiceException;
import com.payments.core.config.exception.InvalidDownstreamRequestException;
import com.payments.core.config.exception.PaymentRejectedException;
import com.payments.core.config.property.BankFacadeProperties;
import com.payments.core.domain.BankPaymentRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

@DisplayName("BankFacadeRestAdapter")
class BankFacadeRestAdapterTest {

    private static final String URL = "http://bank-facade/api/v1/bank/payments";

    private MockRestServiceServer server;
    private BankFacadeRestAdapter adapter;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        server = MockRestServiceServer.createServer(restTemplate);

        BankFacadeProperties properties = new BankFacadeProperties();
        properties.setBaseUrl("http://bank-facade");
        properties.setCreatePaymentPath("/api/v1/bank/payments");

        adapter = new BankFacadeRestAdapter(restTemplate, properties);
    }

    @Test
    @DisplayName("returns true only when the facade answers 201 Created")
    void shouldReturnTrueOnCreated() {
        server.expect(requestTo(URL))
                .andExpect(jsonPath("$.transactionId").value("TRX-1"))
                .andRespond(withStatus(HttpStatus.CREATED));

        assertTrue(adapter.registerPayment(request()));
        server.verify();
    }

    @Test
    @DisplayName("returns false when the facade answers 200 instead of 201")
    void shouldReturnFalseOnOk() {
        server.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.OK));

        assertFalse(adapter.registerPayment(request()));
    }

    @Test
    @DisplayName("raises DownstreamServiceException when the facade is unavailable")
    void shouldFailOnServerError() {
        server.expect(requestTo(URL))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        assertThrows(DownstreamServiceException.class, () -> adapter.registerPayment(request()));
    }

    @Test
    @DisplayName("raises InvalidDownstreamRequestException when the facade rejects the request as malformed")
    void shouldFailOnBadRequest() {
        server.expect(requestTo(URL))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST));

        assertThrows(InvalidDownstreamRequestException.class, () -> adapter.registerPayment(request()));
    }

    @Test
    @DisplayName("raises PaymentRejectedException when the facade responds 422")
    void shouldFailOnUnprocessableEntity() {
        server.expect(requestTo(URL))
                .andRespond(withStatus(HttpStatus.UNPROCESSABLE_ENTITY));

        assertThrows(PaymentRejectedException.class, () -> adapter.registerPayment(request()));
    }

    private BankPaymentRequest request() {
        return BankPaymentRequest.builder()
                .transactionId("TRX-1")
                .customerId(4321L)
                .amount(new BigDecimal("15990.00"))
                .reason("Online payment")
                .urlResponseOk("https://example.com/ok")
                .urlResponseNonOk("https://example.com/nok")
                .build();
    }
}
