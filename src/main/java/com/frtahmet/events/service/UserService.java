package com.frtahmet.events.service;

import com.frtahmet.events.dto.request.UserRequest;
import com.frtahmet.events.dto.response.UserResponse;
import com.frtahmet.events.entity.User;
import com.frtahmet.events.exception.ResourceNotFoundException;
import com.frtahmet.events.mapper.UserMapper;
import com.frtahmet.events.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    public List<UserResponse> getAllUsers() {

        List<User> users = userRepository.findAll();

        logger.info("Fetching all users from the database");
        return users.stream().map(UserMapper::mapUserEntityToDTO).collect(Collectors.toList());
    }

    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id).orElseThrow(() -> {
            logger.error("User not found with id: " + id);
            return new ResourceNotFoundException("User not found with id: " + id);
        });

        logger.info("Fetching user with id: " + id);
        return UserMapper.mapUserEntityToDTO(user);
    }

    public UserResponse createUser(UserRequest userRequest) {

        User user = UserMapper.mapUserDTOToEntity(userRequest);
        user.setCreatedAt(LocalDateTime.now());
        logger.info("Creating new user: " + user.getUsername());

        User savedUser = userRepository.save(user);
        return UserMapper.mapUserEntityToDTO(savedUser);
    }

    public UserResponse updateUser(Long id, UserRequest userRequest) {
        User existingUser = userRepository.findById(id).orElseThrow(() -> {
            logger.error("User not found with id: " + id);
            return new ResourceNotFoundException("User not found with id: " + id);
        });
        existingUser.setUsername(userRequest.getUsername());
        existingUser.setPassword(userRequest.getPassword());
        existingUser.setFullName(userRequest.getFullName());
        existingUser.setUpdatedAt(LocalDateTime.now());

        User updatedUser = userRepository.save(existingUser);

        logger.info("Updating user with id: " + id);
        return UserMapper.mapUserEntityToDTO(updatedUser);
    }

    public void deleteUser(Long id) {
        User existingUser = userRepository.findById(id).orElseThrow(() -> {
            logger.error("User not found with id: " + id);
            return new ResourceNotFoundException("User not found with id: " + id);
        });
        userRepository.delete(existingUser);
        logger.info("Deleted user with id: " + id);
    }
}
