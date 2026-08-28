package com.payments.core.adapter.controller;

import com.payments.core.adapter.controller.model.CreatePaymentRequest;
import com.payments.core.adapter.controller.model.CreatePaymentResponse;
import com.payments.core.adapter.controller.model.ResponseRest;
import com.payments.core.adapter.controller.processor.RequestProcessor;
import com.payments.core.application.port.in.CreatePaymentCommand;
import com.payments.core.config.error.ApiErrorResponse;
import io.micrometer.tracing.Tracer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping(value = "/api/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Payments", description = "Payment orchestration")
public class PaymentControllerAdapter {

    private final Tracer tracer;
    private final RequestProcessor classRequestProcessor;
    private final CreatePaymentCommand createPaymentCommand;

    public PaymentControllerAdapter(Tracer tracer,
                                     RequestProcessor classRequestProcessor,
                                     CreatePaymentCommand createPaymentCommand) {
        this.tracer = tracer;
        this.classRequestProcessor = classRequestProcessor;
        this.createPaymentCommand = createPaymentCommand;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "/payments", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Register a payment",
            description = "Generates a transaction id, publishes it to Kafka asynchronously and "
                    + "registers the payment through the bank facade. Responds 201 only when the "
                    + "facade confirms the operation.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Payment registered"),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "The bank did not confirm the payment",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "502", description = "A downstream service is unavailable",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseRest<CreatePaymentResponse> createPayment(
            HttpServletRequest httpServletRequest,
            @Valid @RequestBody CreatePaymentRequest request) {

        log.info("Incoming payment order for customer {}", request.customerId());
        var result = createPaymentCommand.execute(request.toDomain());

        return classRequestProcessor.processRequest(
                RequestProcessor.EnrichedRequest.of(httpServletRequest),
                enrichedRequest -> new ResponseRest<>(enrichedRequest.getId(),
                        HttpStatus.CREATED.value(),
                        enrichedRequest.getRequest().getRequestURI(),
                        CreatePaymentResponse.fromDomain(result),
                        classRequestProcessor.buildMetadata(httpServletRequest, tracer)));
    }
}
