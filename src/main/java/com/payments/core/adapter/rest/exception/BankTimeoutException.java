package com.payments.core.adapter.rest.exception;


import com.payments.core.config.error.ErrorCode;
import com.payments.core.config.exception.BusinessException;

public class BankTimeoutException extends BusinessException {

    public BankTimeoutException(ErrorCode errorCode) {
        super(errorCode);
    }
}
