package com.mfrodriguez.commerce.orders.adapter.in.web;

import com.mfrodriguez.commerce.orders.application.ConcurrentOrderUpdateException;
import com.mfrodriguez.commerce.orders.application.OrderNotFoundException;
import com.mfrodriguez.commerce.orders.domain.DomainException;
import com.mfrodriguez.commerce.orders.domain.IllegalOrderTransitionException;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Translates business errors to HTTP (RFC 9457 problem details). The domain knows nothing about status codes. */
@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler
    ProblemDetail notFound(OrderNotFoundException e) {
        return problem(404, e);
    }

    @ExceptionHandler({IllegalOrderTransitionException.class, ConcurrentOrderUpdateException.class})
    ProblemDetail conflict(RuntimeException e) {
        return problem(409, e);
    }

    @ExceptionHandler
    ProblemDetail ruleBroken(DomainException e) {
        return problem(422, e);
    }

    private static ProblemDetail problem(int status, RuntimeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(status), e.getMessage());
    }
}
