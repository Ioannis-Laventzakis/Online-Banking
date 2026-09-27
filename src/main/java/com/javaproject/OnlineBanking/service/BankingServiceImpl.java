package com.javaproject.OnlineBanking.service;

import com.javaproject.OnlineBanking.model.Account;
import com.javaproject.OnlineBanking.model.User;
import com.javaproject.OnlineBanking.exception.AccountNotFoundException;
import com.javaproject.OnlineBanking.exception.InsufficientFundsException;
import com.javaproject.OnlineBanking.exception.InvalidAmountException;
import com.javaproject.OnlineBanking.exception.InvalidTransferException;
import com.javaproject.OnlineBanking.exception.UnauthorizedAccountAccessException;
import com.javaproject.OnlineBanking.exception.UserNotFoundException;
import com.javaproject.OnlineBanking.repository.AccountRepository;
import com.javaproject.OnlineBanking.repository.UserRepository;
import com.javaproject.OnlineBanking.unit.AccountNumberGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

/**
 * Implementation of the BankingService interface.
 * Provides methods for managing bank accounts and transactions.
 */
@Service
public class BankingServiceImpl implements BankingService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public BankingServiceImpl(AccountRepository accountRepository, UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    /**
     * Opens a new account for a user with an initial deposit.
     *
     * @param accountType the type of the account
     * @param initialDeposit the initial deposit amount, which may be zero for a new account
     * @param username the authenticated account owner's username
     */
    @Override
    @Transactional
    public void openNewAccount(String accountType, BigDecimal initialDeposit, String username) {
        validateAmount(initialDeposit, true);
        User user = userRepository.findUserByUsername(username);
        if (user == null) {
            throw new UserNotFoundException();
        }
        Account account = new Account();
        account.setAccountNumber(AccountNumberGenerator.generateAccountNumber());
        account.setAccountType(accountType);
        account.setBalance(normalize(initialDeposit));
        account.setUser(user);
        accountRepository.save(account);
    }

    /**
     * Deposits money into an account.
     *
     * @param accountNumber the account number
     * @param amount the positive amount to deposit
     * @param username the authenticated account owner's username
     */
    @Override
    @Transactional
    public void depositMoney(String accountNumber, BigDecimal amount, String username) {
        validateAmount(amount, false);
        Account account = lockAccount(accountNumber);
        verifyOwner(account, username);
        account.setBalance(account.getBalance().add(normalize(amount)));
    }

    /**
     * Withdraws money from an account.
     *
     * @param accountNumber the account number
     * @param amount the positive amount to withdraw
     * @param username the authenticated account owner's username
     */
    @Override
    @Transactional
    public void withdrawMoney(String accountNumber, BigDecimal amount, String username) {
        validateAmount(amount, false);
        Account account = lockAccount(accountNumber);
        verifyOwner(account, username);
        if (account.getBalance().compareTo(normalize(amount)) < 0) {
            throw new InsufficientFundsException();
        }
        account.setBalance(account.getBalance().subtract(normalize(amount)));
    }

    /**
     * Transfers money from one account to another.
     *
     * @param fromAccount the account number to transfer from
     * @param toAccount the account number to transfer to
     * @param amount the positive amount to transfer
     * @param username the authenticated owner of the source account
     */
    @Override
    @Transactional
    public void transferMoney(String fromAccount, String toAccount, BigDecimal amount, String username) {
        validateAmount(amount, false);
        if (fromAccount.equals(toAccount)) {
            throw new InvalidTransferException();
        }

        // Lock in stable account-number order so opposing transfers cannot deadlock each other.
        List<String> lockOrder = List.of(fromAccount, toAccount).stream().sorted(Comparator.naturalOrder()).toList();
        Account first = lockAccount(lockOrder.get(0));
        Account second = lockAccount(lockOrder.get(1));
        Account source = first.getAccountNumber().equals(fromAccount) ? first : second;
        Account destination = first.getAccountNumber().equals(toAccount) ? first : second;

        verifyOwner(source, username);
        BigDecimal normalizedAmount = normalize(amount);
        if (source.getBalance().compareTo(normalizedAmount) < 0) {
            throw new InsufficientFundsException();
        }
        source.setBalance(source.getBalance().subtract(normalizedAmount));
        destination.setBalance(destination.getBalance().add(normalizedAmount));
    }

    private Account lockAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumberForUpdate(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException();
        }
        return account;
    }

    private void verifyOwner(Account account, String username) {
        if (!account.getUser().getUsername().equals(username)) {
            throw new UnauthorizedAccountAccessException();
        }
    }

    private void validateAmount(BigDecimal amount, boolean allowZero) {
        if (amount == null || (allowZero ? amount.signum() < 0 : amount.signum() <= 0)
                || amount.scale() > 2 || amount.precision() - amount.scale() > 12) {
            throw new InvalidAmountException();
        }
    }

    private BigDecimal normalize(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.UNNECESSARY);
    }
}