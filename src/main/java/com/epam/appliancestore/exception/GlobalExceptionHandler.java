package com.epam.appliancestore.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ModelAndView handleResourceNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        ModelAndView mav = new ModelAndView("error");
        mav.setStatus(HttpStatus.NOT_FOUND);
        mav.addObject("errorMessage", ex.getMessage());
        mav.addObject("url", request.getRequestURL());
        return mav;
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ModelAndView handleUserAlreadyExists(UserAlreadyExistsException ex, HttpServletRequest request) {
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("errorMessage", ex.getMessage());
        mav.addObject("url", request.getRequestURL());
        return mav;
    }

    @ExceptionHandler({InvalidVoucherException.class, InsufficientStockException.class, EmptyCartException.class})
    public ModelAndView handleBusinessExceptions(RuntimeException ex, HttpServletRequest request) {
        log.warn("Business exception {}: {}", ex.getClass().getSimpleName(), ex.getMessage());
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("errorMessage", ex.getMessage());
        mav.addObject("url", request.getRequestURL());
        return mav;
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleGeneralError(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception at {}: ", request.getRequestURL(), ex);
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("errorMessage", "app.error"); // Mapped to i18n
        mav.addObject("url", request.getRequestURL());
        return mav;
    }
}
