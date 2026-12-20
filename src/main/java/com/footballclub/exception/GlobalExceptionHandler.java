package com.footballclub.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Centralized error handling for the HTML pages: shows templates/error.html with a
 * human-readable message instead of a stack trace.
 * (Errors in forms are shown next to the form by the controllers themselves.)
 */
@ControllerAdvice(basePackages = "com.footballclub.controller")
@Order(Ordered.LOWEST_PRECEDENCE)
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(EntityNotFoundException.class)
    public ModelAndView notFound(EntityNotFoundException ex, HttpServletRequest request, HttpServletResponse response) {
        return errorPage(HttpStatus.NOT_FOUND, "Not found", ex.getMessage(), request, response);
    }

    @ExceptionHandler({NoResourceFoundException.class, MethodArgumentTypeMismatchException.class})
    public ModelAndView badUrl(Exception ex, HttpServletRequest request, HttpServletResponse response) {
        return errorPage(HttpStatus.NOT_FOUND, "Page not found",
                "The page you are looking for does not exist.", request, response);
    }

    @ExceptionHandler(FootballClubException.class)
    public ModelAndView business(FootballClubException ex, HttpServletRequest request, HttpServletResponse response) {
        return errorPage(HttpStatus.BAD_REQUEST, "Operation not allowed", ex.getMessage(), request, response);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ModelAndView dataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request,
                                      HttpServletResponse response) {
        log.warn("Constraint violation: {}", ex.getMostSpecificCause().getMessage());
        return errorPage(HttpStatus.CONFLICT, "Database constraint violated",
                "The change conflicts with existing data (for example a duplicate value).", request, response);
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView unexpected(Exception ex, HttpServletRequest request, HttpServletResponse response) {
        log.error("Unexpected error on {}", request.getRequestURI(), ex);
        return errorPage(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong",
                "An unexpected error occurred. Please try again.", request, response);
    }

    private ModelAndView errorPage(HttpStatus status, String title, String message,
                                   HttpServletRequest request, HttpServletResponse response) {
        response.setStatus(status.value());
        ModelAndView mav = new ModelAndView("error");
        mav.setStatus(status);
        mav.addObject("status", status.value());
        mav.addObject("title", title);
        mav.addObject("message", message);
        mav.addObject("path", request.getRequestURI());
        mav.addObject("currentPath", request.getRequestURI());
        return mav;
    }
}
