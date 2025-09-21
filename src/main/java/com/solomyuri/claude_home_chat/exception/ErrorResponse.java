package com.solomyuri.claude_home_chat.exception;

public class ErrorResponse {

    private String errorCode;
    private String message;

    public ErrorResponse() {
    }

    public ErrorResponse(String errorCode, String message) {
	this.errorCode = errorCode;
	this.message = message;
    }

    public String getErrorCode() {
	return errorCode;
    }

    public String getMessage() {
	return message;
    }
}
