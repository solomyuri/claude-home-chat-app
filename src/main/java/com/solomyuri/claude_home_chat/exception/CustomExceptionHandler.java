package com.solomyuri.claude_home_chat.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Component
@ControllerAdvice
public class CustomExceptionHandler {

    @ExceptionHandler(AppException.class)
    ResponseEntity<ErrorResponse> handleAppError(AppException ex) {
	return ResponseEntity.status(ex.getStatus())
		.body(new ErrorResponse(ex.getStatus().getReasonPhrase(), ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorResponse> handleException(AppException ex) {
	return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	        .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(), ex.getMessage()));
    }
}
