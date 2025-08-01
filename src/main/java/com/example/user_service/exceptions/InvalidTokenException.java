package com.example.user_service.exceptions;

public class InvalidTokenException extends Exception {
    private String message;

    public InvalidTokenException(String message) {

        super(message);
    }


}
