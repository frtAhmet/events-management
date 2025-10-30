package com.frtahmet.events.service;

import com.frtahmet.events.dto.request.UserRequest;
import com.frtahmet.events.dto.response.UserResponse;
import com.frtahmet.events.entity.User;
import com.frtahmet.events.exception.ResourceNotFoundException;
import com.frtahmet.events.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User user;
    private UserRequest userRequest;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .username("testuser")
                .password("password123")
                .fullName("Test User")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        userRequest = UserRequest.builder()
                .username("newuser")
                .password("newpassword")
                .fullName("New User")
                .build();
    }

    // --- GET ALL USERS ---
    @Test
    void getAllUsers_shouldReturnUsers() {
        when(userRepository.findAll()).thenReturn(List.of(user));

        List<UserResponse> users = userService.getAllUsers();

        assertNotNull(users);
        assertEquals(1, users.size());
        assertEquals("testuser", users.get(0).getUsername());
        verify(userRepository, times(1)).findAll();
    }

    // --- GET USER BY ID (FOUND) ---
    @Test
    void getUserById_shouldReturnUser_whenFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponse response = userService.getUserById(1L);

        assertNotNull(response);
        assertEquals(user.getUsername(), response.getUsername());
        verify(userRepository, times(1)).findById(1L);
    }

    // --- GET USER BY ID (NOT FOUND) ---
    @Test
    void getUserById_shouldThrowException_whenNotFound() {
        when(userRepository.findById(2L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> userService.getUserById(2L));

        assertEquals("User not found with id: 2", exception.getMessage());
        verify(userRepository, times(1)).findById(2L);
    }

    // --- CREATE USER ---
    @Test
    void createUser_shouldCreateSuccessfully() {
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(2L); // simulate DB assigning an ID
            return u;
        });

        UserResponse response = userService.createUser(userRequest);

        assertNotNull(response);
        assertEquals("newuser", response.getUsername());
        verify(userRepository, times(1)).save(any(User.class));
    }

    // --- UPDATE USER (FOUND) ---
    @Test
    void updateUser_shouldUpdateSuccessfully_whenFound() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse updatedUser = userService.updateUser(user.getId(), userRequest);

        assertNotNull(updatedUser);
        assertEquals("newuser", updatedUser.getUsername());
        verify(userRepository, times(1)).findById(user.getId());
        verify(userRepository, times(1)).save(any(User.class));
    }

    // --- UPDATE USER (NOT FOUND) ---
    @Test
    void updateUser_shouldThrowException_whenNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> userService.updateUser(999L, userRequest));

        assertEquals("User not found with id: 999", exception.getMessage());
        verify(userRepository, times(1)).findById(999L);
        verify(userRepository, never()).save(any(User.class));
    }

    // --- DELETE USER (FOUND) ---
    @Test
    void deleteUser_shouldDeleteSuccessfully_whenFound() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        userService.deleteUser(user.getId());

        verify(userRepository, times(1)).findById(user.getId());
        verify(userRepository, times(1)).delete(user);
    }

    // --- DELETE USER (NOT FOUND) ---
    @Test
    void deleteUser_shouldThrowException_whenNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> userService.deleteUser(999L));

        assertEquals("User not found with id: 999", exception.getMessage());
        verify(userRepository, times(1)).findById(999L);
        verify(userRepository, never()).delete(any(User.class));
    }
}
