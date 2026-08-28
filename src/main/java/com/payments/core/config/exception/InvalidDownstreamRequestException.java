package com.payments.core.config.exception;

import com.payments.core.config.error.ErrorCode;

public class InvalidDownstreamRequestException extends BusinessException {

    public InvalidDownstreamRequestException(ErrorCode errorCode) {
        super(errorCode);
    }
}
