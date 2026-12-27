package com.benevenuto.tech.challenge.dto.response;

import com.benevenuto.tech.challenge.entity.User;
import com.benevenuto.tech.challenge.entity.UserType;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String name,
        String email,
        String login,
        UserType userType,
        String address,
        LocalDateTime lastModifiedAt
) {

    public static UserResponse fromEntity(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getLogin(),
                user.getUserType(),
                user.getAddress(),
                user.getLastModifiedAt()
        );
    }
}