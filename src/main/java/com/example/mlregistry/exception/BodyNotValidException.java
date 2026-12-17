package com.example.mlregistry.exception;

public class BodyNotValidException extends ApiException {

    public BodyNotValidException(String message) {
        super(ErrorCode.BODY_NOT_VALID, message);
    }
}