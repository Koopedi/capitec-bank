package com.capitec.statement.api;

import com.capitec.statement.service.StatementExceptions.ExpiredDownloadTokenException;
import com.capitec.statement.service.StatementExceptions.InvalidDownloadTokenException;
import com.capitec.statement.service.StatementExceptions.InvalidStatementException;
import com.capitec.statement.service.StatementExceptions.StatementTooLargeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class StatementExceptionHandler {
    @ExceptionHandler(InvalidStatementException.class)
    ProblemDetail invalidStatement(InvalidStatementException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(StatementTooLargeException.class)
    ProblemDetail tooLarge(StatementTooLargeException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.PAYLOAD_TOO_LARGE, exception.getMessage());
    }

    @ExceptionHandler(InvalidDownloadTokenException.class)
    ProblemDetail invalidToken(InvalidDownloadTokenException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    @ExceptionHandler(ExpiredDownloadTokenException.class)
    ProblemDetail expiredToken(ExpiredDownloadTokenException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.GONE, exception.getMessage());
    }
}