package com.fashionshop.config;

import com.fashionshop.exception.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Показва бизнес грешките (напр. недостатъчна наличност) на страница с грешка, ако не са обработени по-рано. */
@ControllerAdvice
public class ErrorAdvice {

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleBusiness(BusinessException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "error-page";
    }
}
