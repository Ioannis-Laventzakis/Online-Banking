package com.javaproject.OnlineBanking.exception;

import org.springframework.http.HttpStatus;

public class DuplicateUsernameException extends BankingException {
    public DuplicateUsernameException() {
        super("That username is already registered.", HttpStatus.CONFLICT);
    }
}
