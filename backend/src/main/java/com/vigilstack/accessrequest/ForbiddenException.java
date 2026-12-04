package com.vigilstack.accessrequest;

public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) { super(message); }
}
