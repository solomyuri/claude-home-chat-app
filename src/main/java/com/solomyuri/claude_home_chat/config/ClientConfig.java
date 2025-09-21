package com.solomyuri.claude_home_chat.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;

import com.solomyuri.claude_home_chat.properties.ClaudeProperties;

import io.netty.handler.logging.LogLevel;
import reactor.netty.http.client.HttpClient;
import reactor.netty.transport.logging.AdvancedByteBufFormat;

@Configuration
@EnableConfigurationProperties(ClaudeProperties.class)
public class ClientConfig {

    private final ClaudeProperties claudeProperties;

    public ClientConfig(ClaudeProperties claudeProperties) {
	this.claudeProperties = claudeProperties;
    }

    @Bean
    WebClient webClient(WebClient.Builder builder) {
	return builder
	        .baseUrl(claudeProperties.getHost())
	        .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
	        .defaultHeader("x-api-key", claudeProperties.getApiKey())
	        .defaultHeader("anthropic-version", claudeProperties.getAnthropicVersion())
	        .clientConnector(new ReactorClientHttpConnector(HttpClient.create()
	                .wiretap("reactor.netty.http.client.HttpClient", LogLevel.DEBUG,
	                        AdvancedByteBufFormat.TEXTUAL)))
	        .codecs(clientCodecConfigurer -> clientCodecConfigurer.defaultCodecs()
	                .maxInMemorySize(1024 * 1024 * 10))
	        .build();
    }
}
