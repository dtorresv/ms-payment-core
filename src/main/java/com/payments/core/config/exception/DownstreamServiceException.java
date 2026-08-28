package com.payments.core.config.exception;

import com.payments.core.config.error.ErrorCode;

public class DownstreamServiceException extends BusinessException {

    public DownstreamServiceException(ErrorCode errorCode) {
        super(errorCode);
    }
}
