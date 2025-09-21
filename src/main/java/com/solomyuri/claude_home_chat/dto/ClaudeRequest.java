package com.solomyuri.claude_home_chat.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ClaudeRequest {
    private String model;
    
    @JsonProperty("max_tokens")
    private Integer maxTokens;
    
    private List<Message> messages;

    public ClaudeRequest() {}

    public ClaudeRequest(String model, Integer maxTokens, List<Message> messages) {
        this.model = model;
        this.maxTokens = maxTokens;
        this.messages = messages;
    }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    
    public Integer getMaxTokens() { return maxTokens; }
    public void setMaxTokens(Integer maxTokens) { this.maxTokens = maxTokens; }
    
    public List<Message> getMessages() { return messages; }
    public void setMessages(List<Message> messages) { this.messages = messages; }
}