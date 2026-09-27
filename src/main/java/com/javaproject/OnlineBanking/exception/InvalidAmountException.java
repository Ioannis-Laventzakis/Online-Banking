package com.javaproject.OnlineBanking.exception;

import org.springframework.http.HttpStatus;

public class InvalidAmountException extends BankingException {
    public InvalidAmountException() {
        super("Enter a positive amount with no more than two decimal places.", HttpStatus.BAD_REQUEST);
    }
}
