package com.rbac.rbac_engine_api.exception;

public class RbacAccessDeniedException extends RuntimeException {

    public RbacAccessDeniedException(String message) {
        super(message);
    }
}
