package com.krewtrip.user.mapper;

import com.krewtrip.user.dto.RegisterRequest;
import com.krewtrip.user.dto.UserResponse;
import com.krewtrip.user.entity.User;

public class UserMapper {
    public UserResponse toDto(User user){
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getAccountStatus()
        );
    }

    public User toEntity(RegisterRequest request){
        User user = new User();
        user.setFullName(request.fullName());
        user.setEmail(request.email());
        user.setPasswordHash(request.password());

        return user;
    }
}
