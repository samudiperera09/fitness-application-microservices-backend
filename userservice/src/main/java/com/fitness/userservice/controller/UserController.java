package com.fitness.userservice.controller;


import com.fitness.userservice.dto.ApiResponseDTO;
import com.fitness.userservice.dto.UserResponseDTO;
import com.fitness.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.fitness.userservice.dto.RegisterRequestDTO;

@RestController
@RequestMapping("/api/users")
@AllArgsConstructor
public class UserController {

    private UserService userService;

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponseDTO<UserResponseDTO>> getUserProfile(@PathVariable String userId){
        try {
            ApiResponseDTO<UserResponseDTO> response = userService.getUserProfile(userId);
            System.out.println(response);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(new ApiResponseDTO<>(false, 500, "An error occurred while getting the user profile", null));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponseDTO<UserResponseDTO>> register(@Valid @RequestBody RegisterRequestDTO request){
        try {
            ApiResponseDTO<UserResponseDTO> response = userService.register(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(new ApiResponseDTO<>(false, 500, "An error occurred while registering the user", null));
        }
    }

    @GetMapping("/{userId}/validate")
    public ResponseEntity<ApiResponseDTO<Boolean>> validateUser(@PathVariable String userId){
        try {
            ApiResponseDTO<Boolean> response = userService.existsByUserId(userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(new ApiResponseDTO<>(false, 400, "An error occurred while validating the user", null));
        }
    }

}
