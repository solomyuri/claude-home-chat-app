package com.solomyuri.claude_home_chat.controller;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.solomyuri.claude_home_chat.dto.ChatSession;
import com.solomyuri.claude_home_chat.dto.MessageResponse;
import com.solomyuri.claude_home_chat.exception.AppException;
import com.solomyuri.claude_home_chat.service.ChatStorageService;
import com.solomyuri.claude_home_chat.service.ClaudeService;

@Controller
public class ClaudeController {

    @Autowired
    private ClaudeService claudeService;

    @Autowired
    private ChatStorageService chatStorageService;

    @GetMapping("/")
    public String index(Model model) {
	List<ChatSession> recentChats = chatStorageService.getAllSessions();
	model.addAttribute("recentChats", recentChats.subList(0, Math.min(10, recentChats.size())));
	return "chat";
    }

    @PostMapping("/chat")
    @ResponseBody
    public ResponseEntity<MessageResponse> sendMessage(@RequestBody Map<String, String> request) {
	String message = request.get("message");
	String sessionId = request.getOrDefault("sessionId", "default");

	return ResponseEntity.ok(new MessageResponse(claudeService.sendMessageToClaude(message, sessionId)));
    }

    @PostMapping("/clear-history")
    @ResponseBody
    public ResponseEntity<MessageResponse> clearHistory(@RequestBody Map<String, String> request) {
	String sessionId = request.getOrDefault("sessionId", "default");
	chatStorageService.clearSession(sessionId);

	return ResponseEntity.ok(new MessageResponse("История чата очищена"));
    }

    @GetMapping("/sessions")
    @ResponseBody
    public ResponseEntity<List<ChatSession>> getAllSessions() {
	List<ChatSession> sessions = chatStorageService.getAllSessions();
	return ResponseEntity.ok(sessions);
    }

    @GetMapping("/sessions/{sessionId}")
    @ResponseBody
    public ResponseEntity<ChatSession> getSession(@PathVariable String sessionId) {
	ChatSession session = chatStorageService.getOrCreateSession(sessionId);
	return ResponseEntity.ok(session);
    }

    @DeleteMapping("/sessions/{sessionId}")
    @ResponseBody
    public ResponseEntity<MessageResponse> deleteSession(@PathVariable String sessionId) {
	chatStorageService.deleteSession(sessionId);
	return ResponseEntity.ok(new MessageResponse("Сессия удалена"));
    }

    @GetMapping("/export/{sessionId}")
    public ResponseEntity<Resource> exportSession(@PathVariable String sessionId) {
	try {
	    String exportData = chatStorageService.exportSession(sessionId);
	    ByteArrayResource resource = new ByteArrayResource(exportData.getBytes(StandardCharsets.UTF_8));

	    String filename = "claude_chat_" + sessionId + "_" +
	            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".json";

	    return ResponseEntity.ok()
	            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
	            .contentType(MediaType.APPLICATION_JSON)
	            .body(resource);
	} catch (Exception e) {
	    return ResponseEntity.badRequest().build();
	}
    }

    @GetMapping("/export/all")
    public ResponseEntity<Resource> exportAllSessions() {
	try {
	    String exportData = chatStorageService.exportAllSessions();
	    ByteArrayResource resource = new ByteArrayResource(exportData.getBytes(StandardCharsets.UTF_8));

	    String filename = "claude_chats_all_" +
	            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".json";

	    return ResponseEntity.ok()
	            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
	            .contentType(MediaType.APPLICATION_JSON)
	            .body(resource);
	} catch (Exception e) {
	    return ResponseEntity.badRequest().build();
	}
    }

    @PostMapping("/import")
    @ResponseBody
    public ResponseEntity<MessageResponse> importChats(@RequestParam("file") MultipartFile file) {
        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            
            if (content.contains("\"sessions\"")) {
                chatStorageService.importAllSessions(content);
                return ResponseEntity.ok(new MessageResponse("Все чаты успешно импортированы"));
            } else {
                chatStorageService.importSession(content);
                return ResponseEntity.ok(new MessageResponse("Чат успешно импортирован"));
            }
        } catch (Exception e) {
             throw new AppException("Ошибка импорта", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/stats")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getStats() {
	Map<String, Object> stats = chatStorageService.getSessionStats();
	return ResponseEntity.ok(stats);
    }

}
