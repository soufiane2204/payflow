package com.payflow.userservice.dto;

import com.payflow.userservice.entity.User;

import java.time.LocalDateTime;

public record UserResponse(
        Long id, String firstName, String lastName,
        String email, String phone, LocalDateTime createdAt){

    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getFirstName(), u.getLastName(),
                u.getEmail(), u.getPhone(), u.getCreatedAt());
    }
}
