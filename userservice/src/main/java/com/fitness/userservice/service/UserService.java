package com.fitness.userservice.service;

import com.fitness.userservice.dto.ApiResponseDTO;
import com.fitness.userservice.dto.RegisterRequestDTO;
import com.fitness.userservice.dto.UserResponseDTO;
import com.fitness.userservice.model.User;
import com.fitness.userservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public ApiResponseDTO<UserResponseDTO> register(RegisterRequestDTO request) {



        if(userRepository.existsByEmail(request.getEmail())){
            User existingUser = userRepository.findByEmail(request.getEmail());
            UserResponseDTO userResponse = new UserResponseDTO();
            userResponse.setId(existingUser.getId());
            userResponse.setKeycloakId(existingUser.getKeycloakId());
            userResponse.setEmail(existingUser.getEmail());
            userResponse.setFirstName(existingUser.getFirstName());
            userResponse.setLastName(existingUser.getLastName());
            userResponse.setCreatedAt(existingUser.getCreatedAt());
            userResponse.setUpdatedAt(existingUser.getUpdatedAt());

            return new ApiResponseDTO<>(false, 400, "User already exists", userResponse);
        }


        User user = new User();
        user.setEmail(request.getEmail());
        user.setKeycloakId(request.getKeycloakId());
        user.setPassword(request.getPassword());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        User savedUser = userRepository.save(user);

        UserResponseDTO userResponse = new UserResponseDTO();
        userResponse.setId(savedUser.getId());
        userResponse.setKeycloakId(savedUser.getKeycloakId());
        userResponse.setEmail(savedUser.getEmail());
        userResponse.setFirstName(savedUser.getFirstName());
        userResponse.setLastName(savedUser.getLastName());
        userResponse.setCreatedAt(savedUser.getCreatedAt());
        userResponse.setUpdatedAt(savedUser.getUpdatedAt());

        return new ApiResponseDTO<>(true, 200, "User registered successfully", userResponse);

    }

    public ApiResponseDTO<Boolean> existsByUserId(String userId) {

        Boolean exists = userRepository.existsByKeycloakId(userId);

        if(exists){
            return new ApiResponseDTO<>(true, 200, "User with the user id " + userId + " exists", true);
        }

        return new ApiResponseDTO<>(true, 200, "User with the user id " + userId + " does not exist", false);
    }

    public ApiResponseDTO<UserResponseDTO> getUserProfile(String userId) {

        User user = userRepository.findById(userId).orElse(null);

        if(user == null){
            return new ApiResponseDTO<>(false, 400, "User not found");
        }

        UserResponseDTO userResponse = new UserResponseDTO();
        userResponse.setFirstName(user.getFirstName());
        userResponse.setLastName(user.getLastName());
        userResponse.setEmail(user.getEmail());
        userResponse.setCreatedAt(user.getCreatedAt());
        userResponse.setUpdatedAt(user.getUpdatedAt());

        System.out.println(userResponse +  "userResponse in service");

        return new ApiResponseDTO<>(true, 200, "User profile retrieved successfully", userResponse);

    }


}
