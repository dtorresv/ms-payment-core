package com.payments.core.config.exception;

import com.payments.core.config.error.ErrorCode;

public class PaymentRejectedException extends BusinessException {

    public PaymentRejectedException(ErrorCode errorCode) {
        super(errorCode);
    }
}
