package com.fitness.activityservice.service;


import com.fitness.activityservice.dto.ActivityRequestDTO;
import com.fitness.activityservice.dto.ActivityResponseDTO;
import com.fitness.activityservice.dto.ApiResponseDTO;
import com.fitness.activityservice.model.Activity;
import com.fitness.activityservice.repository.ActivityRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final UserValidationService userValidationService;
    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.name}")
    private String exchange;

    @Value("${rabbitmq.routing.key}")
    private String routingKey;

    @Autowired
    public ActivityService(ActivityRepository activityRepository, UserValidationService userValidationService, RabbitTemplate rabbitTemplate) {
        this.activityRepository = activityRepository;
        this.userValidationService = userValidationService;
        this.rabbitTemplate = rabbitTemplate;
    }

    public ApiResponseDTO<ActivityResponseDTO> createActivity(ActivityRequestDTO request) {

        boolean isValidUser = userValidationService.validateUser(request.getUserId());

        if (!isValidUser) {
            return new ApiResponseDTO<>(false, 400, "Invalid user " + request.getUserId(), null);
        }

        Activity activity = Activity.builder()
                .userId(request.getUserId())
                .type(request.getType())
                .duration(request.getDuration())
                .caloriesBurned(request.getCaloriesBurned())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .additionalMetrics(request.getAdditionalMetrics())
                .build();

        Activity activitySaved = activityRepository.save(activity);

        //Publish to RabbitMQ for AI processing
        try{
            rabbitTemplate.convertAndSend(exchange, routingKey, activitySaved);
        } catch (Exception e) {
            log.error("Failed to publish to RabbitMQ: ", e);
        }

        return new ApiResponseDTO<>(true, 200, "Activity Created Successfully", mapActivityToDTO(activitySaved));
    }

    public ApiResponseDTO<List<ActivityResponseDTO>> getUserActivities(String userId) {
        List<Activity> activities = activityRepository.getActivitiesByUserId(userId);

        if(activities.isEmpty()) {
            return new ApiResponseDTO<>(true, 200, "No activities created for this user");
        }

        List<ActivityResponseDTO> activitiesDTO = new ArrayList<>();

        for (Activity activity : activities) {
            activitiesDTO.add(mapActivityToDTO(activity));
        }

        return new ApiResponseDTO<>(true, 200, "Activities for user fetched successfully", activitiesDTO);
    }

    public ApiResponseDTO<ActivityResponseDTO> getActivity(String activityId) {
        Activity activity = activityRepository.findById(activityId).orElse(null);

        if(activity == null) {
            return new ApiResponseDTO<>(true, 400, "Activity with id " + activityId + " not found");
        }

        return new ApiResponseDTO<>(true, 200, "Activity fetched successfully", mapActivityToDTO(activity));
    }


    private ActivityResponseDTO mapActivityToDTO(Activity activity) {
        ActivityResponseDTO dto = new ActivityResponseDTO();
        dto.setId(activity.getId());
        dto.setUserId(activity.getUserId());
        dto.setType(activity.getType());
        dto.setDuration(activity.getDuration());
        dto.setCaloriesBurned(activity.getCaloriesBurned());
        dto.setStartTime(activity.getStartTime());
        dto.setEndTime(activity.getEndTime());
        dto.setAdditionalMetrics(activity.getAdditionalMetrics());
        dto.setCreatedAt(activity.getCreatedAt());
        dto.setUpdatedAt(activity.getUpdatedAt());
        return dto;
    }



}
