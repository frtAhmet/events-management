package com.frtahmet.events.mapper;

import com.frtahmet.events.dto.request.UserRequest;
import com.frtahmet.events.dto.response.UserResponse;
import com.frtahmet.events.entity.User;

public class UserMapper {

    public static UserResponse mapUserEntityToDTO(User user) {

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    public static User mapUserDTOToEntity(UserRequest userRequest) {

        User user = new User();
        user.setUsername(userRequest.getUsername());
        user.setPassword(userRequest.getPassword());
        user.setFullName(userRequest.getFullName());
        return user;
    }

}
