package com.solomyuri.claude_home_chat.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "claude")
public class ClaudeProperties {

    private final String host;
    private final String v1Messages;
    private final String apiKey;
    private final String model;
    private final int maxTokens;
    private final String anthropicVersion;

    public String getHost() {
	return host;
    }

    public String getV1Messages() {
	return v1Messages;
    }

    public String getApiKey() {
	return apiKey;
    }

    public String getModel() {
	return model;
    }

    public String getAnthropicVersion() {
	return anthropicVersion;
    }
    
    public int getMaxTokens() {
	return maxTokens;
    }

    public ClaudeProperties(String host, String v1Messages, String apiKey, 
                            String model, String anthropicVersion, int maxTokens) {
	this.host = host;
	this.v1Messages = v1Messages;
	this.apiKey = apiKey;
	this.model = model;
	this.anthropicVersion = anthropicVersion;
	this.maxTokens = maxTokens;
    }

}
