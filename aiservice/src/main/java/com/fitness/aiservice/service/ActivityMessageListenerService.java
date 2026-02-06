package com.fitness.aiservice.service;


import com.fitness.aiservice.dto.ActivityDTO;
import com.fitness.aiservice.model.Recommendation;
import com.fitness.aiservice.repository.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityMessageListenerService {

    private final ActivityAIService aiService;
    private final RecommendationRepository recommendationRepository;

    @RabbitListener(queues = "activity.queue")
    public void processActivity(ActivityDTO activity) {
        log.info("Received activity for processing: {}", activity.getId());

//        log.info("Generated the recommendation for activity: {}", aiService.getRecommendation(activity));

        Recommendation recommendation = aiService.getRecommendation(activity);
        recommendationRepository.save(recommendation);

        log.info("saved the recommendation in the database");
    }

}
