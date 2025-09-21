package com.solomyuri.claude_home_chat.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ClaudeResponse {
    private String id;
    private String type;
    private String role;
    private String model;
    private List<Content> content;
    private Usage usage;
    
    @JsonProperty("stop_reason")
    private String stopReason;

    public ClaudeResponse() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    
    public List<Content> getContent() { return content; }
    public void setContent(List<Content> content) { this.content = content; }
    
    public Usage getUsage() { return usage; }
    public void setUsage(Usage usage) { this.usage = usage; }
    
    public String getStopReason() { return stopReason; }
    public void setStopReason(String stopReason) { this.stopReason = stopReason; }
}

