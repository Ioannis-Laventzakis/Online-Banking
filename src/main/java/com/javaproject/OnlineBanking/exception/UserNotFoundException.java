package com.javaproject.OnlineBanking.exception;

import org.springframework.http.HttpStatus;

public class UserNotFoundException extends BankingException {
    public UserNotFoundException() {
        super("User not found.", HttpStatus.NOT_FOUND);
    }
}
