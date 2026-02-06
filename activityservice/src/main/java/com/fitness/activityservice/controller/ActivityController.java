package com.fitness.activityservice.controller;


import com.fitness.activityservice.dto.ActivityRequestDTO;
import com.fitness.activityservice.dto.ActivityResponseDTO;
import com.fitness.activityservice.dto.ApiResponseDTO;
import com.fitness.activityservice.service.ActivityService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activities")
@AllArgsConstructor
public class ActivityController {

    private ActivityService activityService;

    @PostMapping("/create")
    public ResponseEntity<ApiResponseDTO<ActivityResponseDTO>> createActivity(@RequestBody ActivityRequestDTO request){
        try {
            ApiResponseDTO<ActivityResponseDTO> response = activityService.createActivity(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(new ApiResponseDTO<>(false, 500, "An error occurred while creating the activity", null));
        }
    }

    @GetMapping("/user")
    public ResponseEntity<ApiResponseDTO<List<ActivityResponseDTO>>> getUserActivities(@RequestHeader("X-User-ID") String userId){
        try {
            ApiResponseDTO<List<ActivityResponseDTO>> response = activityService.getUserActivities(userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(new ApiResponseDTO<>(false, 500, "An error occurred while fetching activities for the user", null));
        }
    }

    @GetMapping("/{activityId}")
    public ResponseEntity<ApiResponseDTO<ActivityResponseDTO>> getActivity(@PathVariable String activityId){
        try {
            ApiResponseDTO<ActivityResponseDTO> response = activityService.getActivity(activityId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(new ApiResponseDTO<>(false, 500, "An error occurred while fetching the activity", null));
        }
    }

}
