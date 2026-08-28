package com.payments.core.adapter.controller;

import com.payments.core.adapter.controller.processor.PaymentRequestProcessor;
import com.payments.core.application.port.in.CreatePaymentCommand;
import com.payments.core.config.error.ErrorCode;
import com.payments.core.config.error.GlobalErrorHandler;
import com.payments.core.config.exception.PaymentRejectedException;
import com.payments.core.domain.PaymentResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.tracing.Tracer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("PaymentControllerAdapter")
@ExtendWith(MockitoExtension.class)
class PaymentControllerAdapterTest {

    private static final String URI = "/api/v1/payments";

    @Mock
    private Tracer tracer;
    @Mock
    private CreatePaymentCommand createPaymentCommand;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new PaymentControllerAdapter(
                        tracer, new PaymentRequestProcessor(), createPaymentCommand))
                .setControllerAdvice(new GlobalErrorHandler())
                .build();
    }

    @Test
    @DisplayName("returns 201 when the bank confirms the payment")
    void shouldReturnCreated() throws Exception {
        when(createPaymentCommand.execute(any())).thenReturn(PaymentResult.created("TRX-1"));

        mockMvc.perform(post(URI)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validBody())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.resource").value(URI))
                .andExpect(jsonPath("$.data.transactionId").value("TRX-1"))
                .andExpect(jsonPath("$.data.status").value("CREATED"));
    }

    @Test
    @DisplayName("returns 422 when the bank rejects the payment")
    void shouldReturnUnprocessableEntity() throws Exception {
        when(createPaymentCommand.execute(any()))
                .thenThrow(new PaymentRejectedException(ErrorCode.PAYMENT_REJECTED));

        mockMvc.perform(post(URI)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validBody())))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value(ErrorCode.PAYMENT_REJECTED.getCode()));
    }

    @Test
    @DisplayName("returns 400 when a mandatory field is missing")
    void shouldRejectIncompleteBody() throws Exception {
        Map<String, Object> body = validBody();
        body.remove("urlResponseOk");

        mockMvc.perform(post(URI)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCode.INVALID_REQUEST.getCode()));
    }

    @Test
    @DisplayName("returns 400 when the amount is not positive")
    void shouldRejectNonPositiveAmount() throws Exception {
        Map<String, Object> body = validBody();
        body.put("amount", "0.00");

        mockMvc.perform(post(URI)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest());
    }

    private Map<String, Object> validBody() {
        Map<String, Object> body = new HashMap<>();
        body.put("customerId", 4321);
        body.put("amount", "15990.00");
        body.put("reason", "Online payment");
        body.put("urlResponseOk", "https://example.com/ok");
        body.put("urlResponseNonOk", "https://example.com/nok");
        return body;
    }
}
