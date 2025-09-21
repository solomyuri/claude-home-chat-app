package com.solomyuri.claude_home_chat.exception;

import org.springframework.http.HttpStatus;

@SuppressWarnings("serial")
public class ClaudeApiException extends AppException {

    public ClaudeApiException(String message, HttpStatus status) {
	super(message, status);
    }

}
