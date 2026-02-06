package com.fitness.aiservice.controller;


import com.fitness.aiservice.dto.ApiResponseDTO;
import com.fitness.aiservice.model.Recommendation;
import com.fitness.aiservice.service.RecommendationService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;


    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponseDTO<List<Recommendation>>> getUserRecommendations(@PathVariable String userId) {
        try{
            ApiResponseDTO<List<Recommendation>> response = recommendationService.getUserRecommendations(userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(new ApiResponseDTO<>(false, 400, "An error occured when fetching recommendations", null));
        }
    }

    @GetMapping("/activity/{activityId}")
    public ResponseEntity<ApiResponseDTO<Recommendation>> getActivityRecommendations(@PathVariable String activityId) {
        try{
            ApiResponseDTO<Recommendation> response = recommendationService.getActivityRecommendations(activityId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(new ApiResponseDTO<>(false, 400, "An error occured when fetching recommendations", null));
        }
    }

}
