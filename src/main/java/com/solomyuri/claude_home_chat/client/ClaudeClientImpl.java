package com.solomyuri.claude_home_chat.client;

import java.time.Duration;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;

import com.solomyuri.claude_home_chat.dto.ClaudeRequest;
import com.solomyuri.claude_home_chat.dto.ClaudeResponse;
import com.solomyuri.claude_home_chat.dto.Message;
import com.solomyuri.claude_home_chat.exception.ClaudeApiException;
import com.solomyuri.claude_home_chat.properties.ClaudeProperties;

import reactor.core.publisher.Mono;

@Component
@EnableConfigurationProperties(ClaudeProperties.class)
public class ClaudeClientImpl implements ClaudeClient {

    private final Logger log = LoggerFactory.getLogger(this.getClass());
    private final ClaudeProperties properties;
    private final WebClient webClient;

    public ClaudeClientImpl(ClaudeProperties properties, WebClient webClient) {
	this.properties = properties;
	this.webClient = webClient;
    }
    
    @Override
    public ClaudeResponse processMessage(List<Message> messages)  {
	return webClient.post()
            .uri(properties.getV1Messages())
            .bodyValue(new ClaudeRequest(properties.getModel(), properties.getMaxTokens(), messages))
            .retrieve()
            .onStatus(HttpStatusCode::isError, this::handleErrorStatus)
            .bodyToMono(ClaudeResponse.class)
            .timeout(Duration.ofSeconds(20))
            .onErrorResume(this::handleError)
            .block();
    }

    private Mono<ClaudeApiException> handleErrorStatus(ClientResponse response) {
	HttpStatus status;
	if (response.statusCode().is4xxClientError()) {
	    status = HttpStatus.INTERNAL_SERVER_ERROR;
	} else {
	    status = HttpStatus.BAD_GATEWAY;
	}
	return response.bodyToMono(String.class)
	        .doOnNext(err -> log.error(String.format("Ошибка Claude API %s: %s", response.statusCode(), err)))
	        .flatMap(respBody -> Mono.error(new ClaudeApiException("Ошибка при запросе в Claude AI", status)));
    }
    
    private <T> Mono<T> handleError(Throwable error) {
	if (error instanceof ClaudeApiException) {
	    return Mono.error(error);
	} else {
	    log.error("Claude не доступен: {}", error.getMessage());
	return Mono.error(new ClaudeApiException("Claude не доступен", HttpStatus.BAD_GATEWAY));
	}
    }
}
