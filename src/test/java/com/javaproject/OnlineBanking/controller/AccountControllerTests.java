package com.javaproject.OnlineBanking.controller;

import com.javaproject.OnlineBanking.model.Account;
import com.javaproject.OnlineBanking.model.User;
import com.javaproject.OnlineBanking.repository.AccountRepository;
import com.javaproject.OnlineBanking.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AccountControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        accountRepository.deleteAll();
        userRepository.deleteAll();
        User alice = userRepository.saveAndFlush(new User("alice", "encoded"));
        userRepository.saveAndFlush(new User("bob", "encoded"));
        accountRepository.saveAndFlush(new Account(
                "111111111111", "checking", new BigDecimal("100.00"), alice));
    }

    @Test
    void bankingPagesRequireAuthentication() throws Exception {
        mockMvc.perform(get("/transactions/withdraw"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "alice")
    void rendersTheWithdrawForm() throws Exception {
        mockMvc.perform(get("/transactions/withdraw"))
                .andExpect(status().isOk())
                .andExpect(view().name("withdraw"));
    }

    @Test
    @WithMockUser(username = "alice")
    void rejectsZeroAmountAtTheMvcValidationBoundary() throws Exception {
        mockMvc.perform(post("/transactions/withdraw")
                        .with(csrf())
                        .param("accountNumber", "111111111111")
                        .param("amount", "0.00"))
                .andExpect(status().isOk())
                .andExpect(view().name("withdraw"));
    }

    @Test
    @WithMockUser(username = "alice")
    void ignoresClientSuppliedUsernameWhenOperatingOnAnAccount() throws Exception {
        mockMvc.perform(post("/transactions/withdraw")
                        .with(csrf())
                        .param("accountNumber", "111111111111")
                        .param("amount", "1.00")
                        .param("username", "bob"))
                .andExpect(status().is3xxRedirection());

        assertEquals(new BigDecimal("99.00"),
                accountRepository.findByAccountNumber("111111111111").getBalance());
    }
}
