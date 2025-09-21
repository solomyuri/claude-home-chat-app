package com.solomyuri.claude_home_chat.exception;

import org.springframework.http.HttpStatus;

@SuppressWarnings("serial")
public class AppException extends RuntimeException {
    
    private HttpStatus status;
    
    public AppException(String message, HttpStatus status) {
	super(message);
	this.status = status;
    }

    public HttpStatus getStatus() {
	return status;
    }

}
