package com.javaproject.OnlineBanking.controller;

import com.javaproject.OnlineBanking.dto.SignupForm;
import com.javaproject.OnlineBanking.service.UserServiceImpl;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class UserController {

    private final UserServiceImpl userService;

    public UserController(UserServiceImpl userService) {
        this.userService = userService;
    }

    @GetMapping("/signup")
    public String showRegistrationForm(Model model) {
        model.addAttribute("form", new SignupForm());
        return "signup";
    }

    @PostMapping("/signup")
    public String signUp(
            @Valid @ModelAttribute("form") SignupForm form,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "signup";
        }
        userService.saveUser(form.getUsername(), form.getPassword());
        return "redirect:/login?success=true";
    }

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("errorMessage", "Invalid Credentials !!");
        return "login";
    }
}