package com.fitness.gateway.user;

import com.fitness.gateway.dto.ApiResponseDTO;
import com.fitness.gateway.dto.RegisterRequestDTO;
import com.fitness.gateway.dto.UserResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final WebClient userServiceWebClient;

    public Mono<UserResponseDTO>  registerUser(RegisterRequestDTO request) {
        log.info("Calling User Registration for email: {}", request.getEmail());

        return userServiceWebClient.post()
                .uri("/api/users/register")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(UserResponseDTO.class)
                .onErrorResume(WebClientResponseException.class, e -> {
                    if (e.getStatusCode() == HttpStatus.BAD_REQUEST) {
                        return Mono.error(new RuntimeException("Bad Request: " + e.getMessage()));
                    } else if (e.getStatusCode() == HttpStatus.INTERNAL_SERVER_ERROR) {
                        return Mono.error(new RuntimeException("Internal Server Error: " + e.getMessage()));
                    }
                    return Mono.error(new RuntimeException("Unexpected error " + e.getMessage()));
                });


    }

    public Mono<Boolean> validateUser(String userId) {
        return userServiceWebClient.get()
                .uri("/api/users/{userId}/validate", userId)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<ApiResponseDTO<Boolean>>() {})
                .map(resp -> Boolean.TRUE.equals(resp.getData()))   // ApiResponseDTO<Boolean> -> Boolean
                .onErrorResume(WebClientResponseException.class, e -> {
                    if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                        return Mono.error(new RuntimeException("User not found " + userId));
                    } else if (e.getStatusCode() == HttpStatus.BAD_REQUEST) {
                        return Mono.error(new RuntimeException("Invalid request " + userId));
                    }
                    return Mono.error(new RuntimeException("Unexpected error " + e.getMessage()));
                });
    }
}
