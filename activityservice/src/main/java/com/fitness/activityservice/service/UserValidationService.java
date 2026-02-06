package com.fitness.activityservice.service;

import com.fitness.activityservice.dto.ApiResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
@RequiredArgsConstructor
public class UserValidationService {

    private final WebClient userServiceWebClient;

    public boolean validateUser(String userId) {
        try {
            ApiResponseDTO<Boolean> response = userServiceWebClient.get()
                    .uri("/api/users/{userId}/validate", userId)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<ApiResponseDTO<Boolean>>() {})
                    .block();

            // safely extract boolean
            return response != null && Boolean.TRUE.equals(response.getData());

        } catch (WebClientResponseException e) {

            if (e.getStatusCode() == HttpStatus.NOT_FOUND) return false;
            if (e.getStatusCode() == HttpStatus.BAD_REQUEST) return false;

            throw e; // other HTTP errors
        } catch (Exception e) {
            e.printStackTrace(); // decoding errors, connection errors, etc.
            return false;
        }
    }
}
