package com.javaproject.OnlineBanking.unit;

import java.security.SecureRandom;

/**
 * Utility class for generating account numbers.
 */
public class AccountNumberGenerator {

    /**
     * The length of the account number to be generated.
     */
    private static final int ACCOUNT_NUMBER_LENGTH = 12;
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Generates a random 12-digit account number.
     * @return the generated account number as a string.
     */
    public static String generateAccountNumber(){
        StringBuilder accountNumber = new StringBuilder();

        // Generate a random 12-digit account number
        for (int i = 0; i < ACCOUNT_NUMBER_LENGTH; i++) {
            int digit = RANDOM.nextInt(10);
            accountNumber.append(digit);
        }

        return accountNumber.toString();
    }

}