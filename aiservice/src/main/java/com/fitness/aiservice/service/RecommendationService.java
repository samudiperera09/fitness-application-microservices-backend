package com.fitness.aiservice.service;


import com.fitness.aiservice.dto.ApiResponseDTO;
import com.fitness.aiservice.model.Recommendation;
import com.fitness.aiservice.repository.RecommendationRepository;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;

@Service
public class RecommendationService {

    private final RecommendationRepository recommendationRepository;

    @Autowired
    private RecommendationService(RecommendationRepository recommendationRepository) {
        this.recommendationRepository = recommendationRepository;
    }

    public ApiResponseDTO<List<Recommendation>> getUserRecommendations(String userId){
        List<Recommendation> response = recommendationRepository.findByUserId(userId);

        if(response.isEmpty()){
            return new ApiResponseDTO<>(true, 200, "No recommendations found for the user", null);
        }

        return new ApiResponseDTO<>(true, 200, "Recommendations found for the user", response);
    }

    public ApiResponseDTO<Recommendation> getActivityRecommendations(String activityId) {
        Recommendation response = recommendationRepository.findByActivityId(activityId);

        if(response == null){
            return new ApiResponseDTO<>(true, 200, "No recommendations found for the activity", null);
        }

        return new ApiResponseDTO<>(true, 200, "Recommendations found for the activity", response);
    }
}
