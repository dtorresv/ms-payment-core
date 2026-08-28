package com.payments.core.adapter.controller.model;

import com.payments.core.domain.PaymentResult;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Confirmation of a registered payment")
public record CreatePaymentResponse(

        @Schema(example = "TRX-3f9a12c4") String transactionId,
        @Schema(example = "CREATED") String status) {

    public static CreatePaymentResponse fromDomain(PaymentResult result) {
        return new CreatePaymentResponse(result.getTransactionId(), result.getStatus());
    }
}
