package com.example.parking.exception;

public class UnAuthorizedException extends BaseException{
    public UnAuthorizedException() {
    }

    public UnAuthorizedException(String message) {
        super(message);
    }
}
