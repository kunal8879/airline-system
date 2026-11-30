package com.air.mapper;

import com.air.model.Users;
import com.air.payload.dto.UserDTO;

public class UserMapper {

    public static UserDTO toDTO(Users user) {

        if (user == null) return null;

        return UserDTO.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .lastLogin(user.getLastLogin())
                .build();
    }
}
