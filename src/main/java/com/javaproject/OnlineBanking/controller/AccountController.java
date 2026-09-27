package com.javaproject.OnlineBanking.controller;

import com.javaproject.OnlineBanking.dto.AccountOpeningForm;
import com.javaproject.OnlineBanking.dto.MoneyTransactionForm;
import com.javaproject.OnlineBanking.dto.TransferForm;
import com.javaproject.OnlineBanking.service.BankingService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AccountController {

    private final BankingService bankingService;

    public AccountController(BankingService bankingService) {
        this.bankingService = bankingService;
    }

    @GetMapping("/")
    public String showHomePage() {
        return "home";
    }

    @GetMapping("/openAccount")
    public String showOpenAccountForm(Model model) {
        model.addAttribute("form", new AccountOpeningForm());
        return "openAccount";
    }

    @PostMapping("/openAccount")
    public String openNewAccount(
            @Valid @ModelAttribute("form") AccountOpeningForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "openAccount";
        }

        // The owner comes from the authenticated principal, never from submitted form data.
        bankingService.openNewAccount(form.getAccountType(), form.getInitialDeposit(), userDetails.getUsername());
        redirectAttributes.addFlashAttribute("message", "Account successfully created!");
        return "redirect:/accountSuccess";
    }

    @GetMapping("/accountSuccess")
    public String showAccountSuccess() {
        return "accountSuccess";
    }

    @GetMapping("/transactions/deposit")
    public String showDepositForm(Model model) {
        model.addAttribute("form", new MoneyTransactionForm());
        return "deposit";
    }

    @PostMapping("/transactions/deposit")
    public String depositMoney(
            @Valid @ModelAttribute("form") MoneyTransactionForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal UserDetails userDetails) {
        if (bindingResult.hasErrors()) {
            return "deposit";
        }
        bankingService.depositMoney(form.getAccountNumber(), form.getAmount(), userDetails.getUsername());
        return "redirect:/";
    }

    @GetMapping("/transactions/withdraw")
    public String showWithdrawForm(Model model) {
        model.addAttribute("form", new MoneyTransactionForm());
        return "withdraw";
    }

    @PostMapping("/transactions/withdraw")
    public String withdrawMoney(
            @Valid @ModelAttribute("form") MoneyTransactionForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal UserDetails userDetails) {
        if (bindingResult.hasErrors()) {
            return "withdraw";
        }
        bankingService.withdrawMoney(form.getAccountNumber(), form.getAmount(), userDetails.getUsername());
        return "redirect:/";
    }

    @GetMapping("/transactions/transfer")
    public String showTransferForm(Model model) {
        model.addAttribute("form", new TransferForm());
        return "transfer";
    }

    @PostMapping("/transactions/transfer")
    public String transferMoney(
            @Valid @ModelAttribute("form") TransferForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal UserDetails userDetails) {
        if (bindingResult.hasErrors()) {
            return "transfer";
        }
        bankingService.transferMoney(
                form.getFromAccount(), form.getToAccount(), form.getAmount(), userDetails.getUsername());
        return "redirect:/";
    }
}
