package com.javaproject.OnlineBanking.service;

import java.math.BigDecimal;

public interface BankingService {
    void openNewAccount(String accountType, BigDecimal initialDeposit, String username);
    void depositMoney(String accountNumber, BigDecimal amount, String username);
    void withdrawMoney(String accountNumber, BigDecimal amount, String username);
    void transferMoney(String fromAccount, String toAccount, BigDecimal amount, String username);
}