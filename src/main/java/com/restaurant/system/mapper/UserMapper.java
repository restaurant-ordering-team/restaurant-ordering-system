package com.restaurant.system.mapper;

import com.restaurant.system.dto.response.UserResponse;
import com.restaurant.system.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserResponse toResponse(UserEntity userEntity) {
        UserResponse userResponse = new UserResponse();
        userEntity.setUsername(userEntity.getUsername());
        userEntity.setPassword(userEntity.getPassword());
        return userResponse;
    }
}
