package com.solomyuri.claude_home_chat.exception;

import org.springframework.http.HttpStatus;

@SuppressWarnings("serial")
public class StorageException extends AppException {

    public StorageException(String message) {
	super(message, HttpStatus.INTERNAL_SERVER_ERROR);
	// TODO Auto-generated constructor stub
    }

}
