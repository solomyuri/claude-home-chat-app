package com.solomyuri.claude_home_chat.client;

import java.util.List;

import com.solomyuri.claude_home_chat.dto.ClaudeResponse;
import com.solomyuri.claude_home_chat.dto.Message;

public interface ClaudeClient {

    ClaudeResponse processMessage(List<Message> messages);
}
