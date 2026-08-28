package com.payments.core.adapter.rest.exception;

import com.payments.core.config.error.ErrorCode;
import com.payments.core.config.exception.BusinessException;

public class BankNotFoundException extends BusinessException {

    public BankNotFoundException(ErrorCode errorCode) {
        super(errorCode);
    }
}
