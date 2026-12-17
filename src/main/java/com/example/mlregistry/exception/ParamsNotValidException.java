package com.example.mlregistry.exception;

public class ParamsNotValidException extends ApiException {

    public ParamsNotValidException(String message) {
        super(ErrorCode.PARAMS_NOT_VALID, message);
    }
}