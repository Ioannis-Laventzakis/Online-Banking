package com.javaproject.OnlineBanking.exception;

import org.springframework.http.HttpStatus;

public class InvalidTransferException extends BankingException {
    public InvalidTransferException() {
        super("The source and destination accounts must be different.", HttpStatus.BAD_REQUEST);
    }
}
