package com.air.service;

import com.air.payload.dto.UserDTO;
import com.air.payload.response.AuthResponse;

public interface AuthService {

    AuthResponse signup(UserDTO userDto) throws Exception;

    AuthResponse login(String email, String password) throws Exception;
}
