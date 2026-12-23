package com.careflow.common.web.error;

public class PreconditionRequiredException extends RuntimeException{

    public PreconditionRequiredException(String message) {
        super(message);
    }

}
