package com.javaproject.OnlineBanking.repository;

import com.javaproject.OnlineBanking.model.Account;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// This interface extends JpaRepository and is annotated with @Repository
@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    Account findByAccountNumber(String accountNumber);

    // Lock the row before checking and changing its balance to prevent concurrent spending.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select account from Account account where account.accountNumber = :accountNumber")
    Account findByAccountNumberForUpdate(@Param("accountNumber") String accountNumber);
}
