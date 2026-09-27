package com.javaproject.OnlineBanking.exception;

import org.springframework.http.HttpStatus;

public class InsufficientFundsException extends BankingException {
    public InsufficientFundsException() {
        super("The account does not have enough funds for this transaction.", HttpStatus.CONFLICT);
    }
}
