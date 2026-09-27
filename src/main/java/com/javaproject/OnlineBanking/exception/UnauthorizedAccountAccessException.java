package com.javaproject.OnlineBanking.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedAccountAccessException extends BankingException {
    public UnauthorizedAccountAccessException() {
        super("You are not authorized to operate on this account.", HttpStatus.FORBIDDEN);
    }
}
