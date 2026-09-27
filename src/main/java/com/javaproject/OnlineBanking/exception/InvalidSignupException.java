package com.javaproject.OnlineBanking.exception;

import org.springframework.http.HttpStatus;

public class InvalidSignupException extends BankingException {
    public InvalidSignupException() {
        super("The password exceeds the supported BCrypt input length.", HttpStatus.BAD_REQUEST);
    }
}
