package com.javaproject.OnlineBanking.exception;

import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BankingException.class)
    public ModelAndView handleBankingException(BankingException exception) {
        ModelAndView result = new ModelAndView("error");
        result.addObject("errorMessage", exception.getMessage());
        result.setStatus(exception.getStatus());
        return result;
    }

    @ExceptionHandler(BindException.class)
    public ModelAndView handleBindingException() {
        ModelAndView result = new ModelAndView("error");
        result.addObject("errorMessage", "Please check the submitted values and try again.");
        result.setStatus(HttpStatus.BAD_REQUEST);
        return result;
    }
}
