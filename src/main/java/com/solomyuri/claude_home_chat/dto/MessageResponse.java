package com.solomyuri.claude_home_chat.dto;

public class MessageResponse {
    
    private final String status = "success";
    private String response;
    
    public MessageResponse(String response) {
	this.response = response;
    }
    
    public String getStatus() {
	return status;
    }
    public String getResponse() {
	return response;
    }
    public void setResponse(String response) {
	this.response = response;
    }
}
