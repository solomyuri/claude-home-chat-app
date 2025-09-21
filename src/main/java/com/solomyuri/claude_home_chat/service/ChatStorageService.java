package com.solomyuri.claude_home_chat.service;

import java.util.List;
import java.util.Map;

import com.solomyuri.claude_home_chat.dto.ChatSession;

public interface ChatStorageService {

    ChatSession getOrCreateSession(String sessionId);

    List<ChatSession> getAllSessions();
    
    void deleteSession(String sessionId);
    
    void clearSession(String sessionId);
    
    void addMessage(String sessionId, Map<String, Object> message);
    
    List<Map<String, Object>> getMessages(String sessionId);
    
    String exportSession(String sessionId);
    
    String exportAllSessions();
    
    void importSession(String jsonData);
    
    void importAllSessions(String jsonData);
    
    Map<String, Object> getSessionStats();
}
