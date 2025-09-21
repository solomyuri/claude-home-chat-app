package com.solomyuri.claude_home_chat.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.solomyuri.claude_home_chat.dto.ChatSession;
import com.solomyuri.claude_home_chat.exception.StorageException;

import jakarta.annotation.PostConstruct;

@Service
public class ChatStorageServiceImpl implements ChatStorageService {

    @Value("${claude.storage.directory}")
    private String storageDirectory;
    private final Logger log = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, ChatSession> activeSessions = new ConcurrentHashMap<>();

    @PostConstruct
    private void setUp() {
	initializeStorage();
    }
    
    private void initializeStorage() {
	this.objectMapper.registerModule(new JavaTimeModule());
	this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
	try {
	    Path storagePath = Paths.get(storageDirectory);
	    if (!Files.exists(storagePath)) {
		Files.createDirectories(storagePath);
	    }
	} catch (IOException e) {
	    log.error("Не удалось создать директорию для хранения чатов: {}", e.getMessage());
	    throw new StorageException("Не удалось создать директорию для хранения чатов");
	}
    }

    @Override
    public ChatSession getOrCreateSession(String sessionId) {
	ChatSession session = activeSessions.get(sessionId);
	if (session != null) {
	    return session;
	}

	return loadSession(sessionId).map(s -> {
	    activeSessions.put(sessionId, s);
	    return s;})
	        .orElseGet(() -> {
	            ChatSession s = new ChatSession(sessionId);
	            activeSessions.put(sessionId, s);
	            return s;
	        });
    }
    
    @Override
    public List<ChatSession> getAllSessions() {
	List<ChatSession> sessions = new ArrayList<>();

	try {
	    File storageDir = new File(storageDirectory);
	    if (storageDir.exists() && storageDir.isDirectory()) {
		File[] files = storageDir.listFiles((dir, name) -> name.endsWith(".json"));
		if (files != null) {
		    for (File file : files) {
			try {
			    ChatSession session = objectMapper.readValue(file, ChatSession.class);
			    sessions.add(session);
			} catch (IOException e) {
			    log.error("Не удалось загрузить файл {}: {}",file.getName(), e.getMessage());
			}
		    }
		}
	    }
	} catch (Exception e) {
	    log.error("Ошибка при загрузке сессий: {}", e.getMessage());
	}

	return sessions.stream()
	        .sorted((s1, s2) -> s2.getUpdatedAt().compareTo(s1.getUpdatedAt()))
	        .collect(Collectors.toList());
    }
    
    @Override
    public void deleteSession(String sessionId) {
	activeSessions.remove(sessionId);
	try {
	    File sessionFile = new File(storageDirectory, sessionId + ".json");
	    if (sessionFile.exists()) {
		sessionFile.delete();
	    }
	} catch (Exception e) {
	    log.error("Не удалось удалить файл сессии {}: {}",sessionId, e.getMessage());
	    throw new StorageException("Не удалось удалить файл сессии " + sessionId);
	}
    }

    @Override
    public void clearSession(String sessionId) {
	ChatSession session = getOrCreateSession(sessionId);
	session.getMessages().clear();
	session.setUpdatedAt(LocalDateTime.now());
	saveSession(sessionId);
    }

    @Override
    public void addMessage(String sessionId, Map<String, Object> message) {
	ChatSession session = getOrCreateSession(sessionId);
	session.getMessages().add(message);
	session.setUpdatedAt(LocalDateTime.now());
	saveSession(sessionId);
    }
    
    @Override
    public List<Map<String, Object>> getMessages(String sessionId) {
	ChatSession session = getOrCreateSession(sessionId);
	return new ArrayList<>(session.getMessages());
    }

    @Override
    public String exportSession(String sessionId) {
	try {
	    ChatSession session = getOrCreateSession(sessionId);
	    return objectMapper.writeValueAsString(session);
	} catch (Exception e) {
	    log.error("Не удалось экспортировать сессию: {}", e.getMessage());
	    throw new StorageException("Не удалось экспортировать сессию");
	}
    }

    @Override
    public String exportAllSessions() {
	try {
	    List<ChatSession> allSessions = getAllSessions();
	    Map<String, Object> export = new HashMap<>();
	    export.put("exportDate", LocalDateTime.now());
	    export.put("sessions", allSessions);
	    export.put("version", "1.0");

	    return objectMapper.writeValueAsString(export);
	} catch (Exception e) {
	    log.error("Не удалось экспортировать все сессии: {}", e.getMessage());
	    throw new StorageException("Не удалось экспортировать все сессии");
	}
    }

    @Override
    public void importSession(String jsonData) {
	try {
	    ChatSession session = objectMapper.readValue(jsonData, ChatSession.class);
	    activeSessions.put(session.getSessionId(), session);
	    saveSession(session.getSessionId());
	} catch (Exception e) {
	    log.error("Не удалось импортировать сессию: {}", e.getMessage());
	    throw new StorageException("Не удалось импортировать сессию");
	}
    }
    
    @Override
    public void importAllSessions(String jsonData) {
	try {
	    Map<String, Object> importData = objectMapper.readValue(jsonData,
	            new TypeReference<Map<String, Object>>() {
	            });

	    @SuppressWarnings("unchecked")
	    List<Map<String, Object>> sessionsData = (List<Map<String, Object>>) importData.get("sessions");

	    for (Map<String, Object> sessionData : sessionsData) {
		String sessionJson = objectMapper.writeValueAsString(sessionData);
		ChatSession session = objectMapper.readValue(sessionJson, ChatSession.class);
		activeSessions.put(session.getSessionId(), session);
		saveSession(session.getSessionId());
	    }
	} catch (Exception e) {
	    log.error("Не удалось импортировать все сессии: {}", e.getMessage());
	    throw new StorageException("Не удалось импортировать все сессии");
	}
    }
    
    @Override
    public Map<String, Object> getSessionStats() {
	List<ChatSession> sessions = getAllSessions();
	Map<String, Object> stats = new HashMap<>();

	stats.put("totalSessions", sessions.size());
	stats.put("totalMessages", sessions.stream()
	        .mapToInt(s -> s.getMessages().size())
	        .sum());

	if (!sessions.isEmpty()) {
	    stats.put("oldestSession", sessions.stream()
	            .min(Comparator.comparing(ChatSession::getCreatedAt))
	            .map(ChatSession::getCreatedAt)
	            .orElse(null));

	    stats.put("newestSession", sessions.stream()
	            .max(Comparator.comparing(ChatSession::getUpdatedAt))
	            .map(ChatSession::getUpdatedAt)
	            .orElse(null));
	}

	return stats;
    }
    
    private Optional<ChatSession> loadSession(String sessionId) {
	try {
	    File sessionFile = new File(storageDirectory, sessionId + ".json");
	    if (sessionFile.exists()) {
		return Optional.of(objectMapper.readValue(sessionFile, ChatSession.class));
	    }
	} catch (IOException e) {
	    log.error("Не удалось загрузить сессию {}: {}", sessionId, e.getMessage());
	}
	return Optional.empty();
    }

    private void saveSession(String sessionId) {
	ChatSession session = activeSessions.get(sessionId);
	if (session == null) {
	    return;
	}

	session.setUpdatedAt(LocalDateTime.now());

	if (session.getTitle().equals("Новый чат") && !session.getMessages().isEmpty()) {
	    String firstUserMessage = session.getMessages()
	            .stream()
	            .filter(msg -> "user".equals(msg.get("role")))
	            .findFirst()
	            .map(msg -> (String) msg.get("content"))
	            .orElse("Новый чат");

	    session.setTitle(
	            firstUserMessage.length() > 50 ? firstUserMessage.substring(0, 50) + "..." : firstUserMessage);
	}

	try {
	    File sessionFile = new File(storageDirectory, sessionId + ".json");
	    objectMapper.writeValue(sessionFile, session);
	} catch (IOException e) {
	    throw new StorageException("Не удалось сохранить сессию: " + sessionId);
	}
    }
}
