package com.benevenuto.tech.challenge.exception;

public class DuplicateLoginException extends RuntimeException {

    public DuplicateLoginException(String message) {
        super(message);
    }
}