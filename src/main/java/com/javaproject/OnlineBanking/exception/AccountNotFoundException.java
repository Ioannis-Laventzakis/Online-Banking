package com.javaproject.OnlineBanking.exception;

import org.springframework.http.HttpStatus;

public class AccountNotFoundException extends BankingException {
    public AccountNotFoundException() {
        super("Account not found.", HttpStatus.NOT_FOUND);
    }
}
