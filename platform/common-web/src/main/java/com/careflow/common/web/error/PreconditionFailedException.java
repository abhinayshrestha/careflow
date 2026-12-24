package com.careflow.common.web.error;

public class PreconditionFailedException extends RuntimeException{
    public PreconditionFailedException(String detail) {
        super(detail);
    }
}
