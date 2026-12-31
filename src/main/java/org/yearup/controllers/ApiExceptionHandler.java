package org.yearup.controllers;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integrityConflict(DataIntegrityViolationException exception) {
        // Do not disclose SQL, constraint details, or credentials.
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "The requested change conflicts with existing data.");
    }
}
