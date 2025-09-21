package com.solomyuri.claude_home_chat.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;

import com.solomyuri.claude_home_chat.client.ClaudeClient;
import com.solomyuri.claude_home_chat.dto.ChatSession;
import com.solomyuri.claude_home_chat.dto.ClaudeResponse;
import com.solomyuri.claude_home_chat.dto.Message;
import com.solomyuri.claude_home_chat.properties.ClaudeProperties;
@Service
@EnableConfigurationProperties(ClaudeProperties.class)
public class ClaudeServiceImpl implements ClaudeService {
    
    Logger log = LoggerFactory.getLogger(ClaudeServiceImpl.class);

    private final ClaudeClient claudeClient;
    private final ChatStorageService chatStorageService;

    public ClaudeServiceImpl(ChatStorageService chatStorageService, ClaudeClient claudeClient) {
	this.chatStorageService = chatStorageService;
	this.claudeClient = claudeClient;
    }

    @Override
    public String sendMessageToClaude(String messageText, String sessionId) {
	ChatSession session = chatStorageService.getOrCreateSession(sessionId);
	List<Message> messages = convertToMessages(session.getMessages());

	Message userMessage = new Message("user", messageText);
	messages.add(userMessage);

	Map<String, Object> userMessageMap = Map.of(
	        "role", "user",
	        "content", messageText);
	chatStorageService.addMessage(sessionId, userMessageMap);

	ClaudeResponse response = claudeClient.processMessage(messages);
	if (response != null && response.getContent() != null && !response.getContent().isEmpty()) {
	    String claudeResponse = response.getContent().get(0).getText();

	    Map<String, Object> assistantMessageMap = Map.of(
	            "role", "assistant",
	            "content", claudeResponse);
	    chatStorageService.addMessage(sessionId, assistantMessageMap);

	    if (response.getUsage() != null) {
		log.info("Токены: вход={}, выход={}, всего={}",
		        response.getUsage().getInputTokens(),
		        response.getUsage().getOutputTokens(),
		        response.getUsage().getTotalTokens());
	    }
	    return claudeResponse;
	}
	return "Извините, не удалось получить ответ от Claude AI.";
    }
    
    private List<Message> convertToMessages(List<Map<String, Object>> storedMessages) {
	return storedMessages.stream()
	        .map(msgMap -> new Message(
	                (String) msgMap.get("role"),
	                (String) msgMap.get("content")))
	        .collect(Collectors.toList());
    }

}