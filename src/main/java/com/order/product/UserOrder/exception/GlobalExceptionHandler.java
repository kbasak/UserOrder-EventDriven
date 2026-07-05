package com.order.product.UserOrder.exception;

import com.order.product.UserOrder.dto.ErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleException(
            IllegalArgumentException ex) {

        return ResponseEntity.badRequest()
                .body(
                        new ErrorResponse(
                                ex.getMessage(),
                                LocalDateTime.now()
                        )
                );
    }
}