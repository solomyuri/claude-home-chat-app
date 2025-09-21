package com.solomyuri.claude_home_chat.service;

public interface ClaudeService {

    String sendMessageToClaude(String messageText, String sessionId);
}
