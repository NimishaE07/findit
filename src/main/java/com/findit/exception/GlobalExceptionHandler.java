package com.findit.exception;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.dao.DataAccessException;
import org.thymeleaf.exceptions.TemplateInputException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleArgument(IllegalArgumentException ex, Model model){
        model.addAttribute("errorMessage",ex.getMessage());
        return "error/400";
    }
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleUpload(MaxUploadSizeExceededException ex, Model model){
        model.addAttribute("errorMessage","Uploaded images exceed the allowed size.");
        return "error/400";
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied(Model model) {
        return "error/403";
    }

    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleDatabaseFailure(DataAccessException ex, Model model) {
        log.error("Database operation failed while processing a request", ex);
        model.addAttribute("errorMessage", "We couldn't access the database to complete your request. Please try again shortly.");
        return "error/500";
    }

    @ExceptionHandler(TemplateInputException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleTemplateFailure(TemplateInputException ex, Model model) {
        log.error("Failed to render a FindIt page", ex);
        model.addAttribute("errorMessage", "This page could not be displayed because of a server configuration issue.");
        return "error/500";
    }
}
