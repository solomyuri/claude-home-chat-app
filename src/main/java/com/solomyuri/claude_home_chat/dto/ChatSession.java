package com.solomyuri.claude_home_chat.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatSession {
	private String sessionId;
	private String title;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	private List<Map<String, Object>> messages;
	private Map<String, Object> metadata;

	public ChatSession() {
	}

	public ChatSession(String sessionId) {
	    this.sessionId = sessionId;
	    this.title = "Новый чат";
	    this.createdAt = LocalDateTime.now();
	    this.updatedAt = LocalDateTime.now();
	    this.messages = new ArrayList<>();
	    this.metadata = new HashMap<>();
	}

	public String getSessionId() {
	    return sessionId;
	}

	public void setSessionId(String sessionId) {
	    this.sessionId = sessionId;
	}

	public String getTitle() {
	    return title;
	}

	public void setTitle(String title) {
	    this.title = title;
	}

	public LocalDateTime getCreatedAt() {
	    return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
	    this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
	    return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
	    this.updatedAt = updatedAt;
	}

	public List<Map<String, Object>> getMessages() {
	    return messages;
	}

	public void setMessages(List<Map<String, Object>> messages) {
	    this.messages = messages;
	}

	public Map<String, Object> getMetadata() {
	    return metadata;
	}

	public void setMetadata(Map<String, Object> metadata) {
	    this.metadata = metadata;
	}
	
}
