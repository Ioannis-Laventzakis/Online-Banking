package com.javaproject.OnlineBanking.service;

import com.javaproject.OnlineBanking.exception.InsufficientFundsException;
import com.javaproject.OnlineBanking.exception.InvalidSignupException;
import com.javaproject.OnlineBanking.exception.InvalidAmountException;
import com.javaproject.OnlineBanking.exception.AccountNotFoundException;
import com.javaproject.OnlineBanking.exception.UnauthorizedAccountAccessException;
import com.javaproject.OnlineBanking.model.Account;
import com.javaproject.OnlineBanking.model.User;
import com.javaproject.OnlineBanking.repository.AccountRepository;
import com.javaproject.OnlineBanking.repository.UserRepository;
import com.javaproject.OnlineBanking.service.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
class BankingServiceImplTests {

    private static final String OWNER = "alice";
    private static final String OTHER_USER = "bob";

    @Autowired
    private BankingService bankingService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserServiceImpl userService;

    private Account source;
    private Account destination;

    @BeforeEach
    void setUp() {
        accountRepository.deleteAll();
        userRepository.deleteAll();

        User owner = userRepository.saveAndFlush(new User(OWNER, "encoded"));
        User other = userRepository.saveAndFlush(new User(OTHER_USER, "encoded"));
        source = accountRepository.saveAndFlush(new Account(
                "111111111111", "checking", new BigDecimal("100.00"), owner));
        destination = accountRepository.saveAndFlush(new Account(
                "222222222222", "checking", new BigDecimal("10.00"), other));
    }

    @Test
    void rejectsNegativeAndZeroTransactionAmounts() {
        assertThrows(InvalidAmountException.class,
                () -> bankingService.depositMoney(source.getAccountNumber(), new BigDecimal("-1.00"), OWNER));
        assertThrows(InvalidAmountException.class,
                () -> bankingService.withdrawMoney(source.getAccountNumber(), BigDecimal.ZERO, OWNER));
        assertEquals(new BigDecimal("100.00"), balanceOf(source));
    }

    @Test
    void rejectsAmountsWithMoreThanTwoDecimalPlaces() {
        assertThrows(InvalidAmountException.class,
                () -> bankingService.depositMoney(source.getAccountNumber(), new BigDecimal("1.001"), OWNER));
        assertEquals(new BigDecimal("100.00"), balanceOf(source));
    }

    @Test
    void rejectsPasswordsThatExceedTheBcryptByteLimit() {
        assertThrows(InvalidSignupException.class,
                () -> userService.saveUser("charlie", "😊".repeat(19)));
    }

    @Test
    void preventsAnotherUserWithdrawingFromTheAccount() {
        assertThrows(UnauthorizedAccountAccessException.class,
                () -> bankingService.withdrawMoney(source.getAccountNumber(), new BigDecimal("1.00"), OTHER_USER));
        assertEquals(new BigDecimal("100.00"), balanceOf(source));
    }

    @Test
    void preventsAnotherUserTransferringFromTheAccount() {
        assertThrows(UnauthorizedAccountAccessException.class,
                () -> bankingService.transferMoney(
                        source.getAccountNumber(), destination.getAccountNumber(),
                        new BigDecimal("1.00"), OTHER_USER));
        assertEquals(new BigDecimal("100.00"), balanceOf(source));
        assertEquals(new BigDecimal("10.00"), balanceOf(destination));
    }

    @Test
    void rejectsWithdrawalsThatExceedTheAvailableBalance() {
        assertThrows(InsufficientFundsException.class,
                () -> bankingService.withdrawMoney(source.getAccountNumber(), new BigDecimal("100.01"), OWNER));
        assertEquals(new BigDecimal("100.00"), balanceOf(source));
    }

    @Test
    void transfersFundsToAnExistingAccountOwnedByAnotherUser() {
        bankingService.transferMoney(
                source.getAccountNumber(), destination.getAccountNumber(), new BigDecimal("25.50"), OWNER);

        assertEquals(new BigDecimal("74.50"), balanceOf(source));
        assertEquals(new BigDecimal("35.50"), balanceOf(destination));
    }

    @Test
    void rollsBackTransferWhenDestinationDoesNotExist() {
        assertThrows(AccountNotFoundException.class,
                () -> bankingService.transferMoney(
                        source.getAccountNumber(), "333333333333", new BigDecimal("25.00"), OWNER));
        assertEquals(new BigDecimal("100.00"), balanceOf(source));
        assertEquals(new BigDecimal("10.00"), balanceOf(destination));
    }

    @Test
    void serializesConcurrentWithdrawalsToPreventDoubleSpending() throws Exception {
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Boolean> first = executor.submit(() -> withdrawAfterBarrier(ready, start));
            Future<Boolean> second = executor.submit(() -> withdrawAfterBarrier(ready, start));
            ready.await();
            start.countDown();

            int successfulWithdrawals = (first.get() ? 1 : 0) + (second.get() ? 1 : 0);
            assertEquals(1, successfulWithdrawals);
            assertEquals(new BigDecimal("20.00"), balanceOf(source));
        } finally {
            executor.shutdownNow();
        }
    }

    private boolean withdrawAfterBarrier(CountDownLatch ready, CountDownLatch start) throws InterruptedException {
        ready.countDown();
        start.await();
        try {
            bankingService.withdrawMoney(source.getAccountNumber(), new BigDecimal("80.00"), OWNER);
            return true;
        } catch (InsufficientFundsException exception) {
            return false;
        }
    }

    private BigDecimal balanceOf(Account account) {
        return accountRepository.findByAccountNumber(account.getAccountNumber()).getBalance();
    }
}
