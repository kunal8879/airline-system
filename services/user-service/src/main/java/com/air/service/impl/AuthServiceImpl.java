package com.air.service.impl;

import com.air.config.JWTProvider;
import com.air.emuns.UserRole;
import com.air.mapper.UserMapper;
import com.air.model.Users;
import com.air.payload.dto.UserDTO;
import com.air.payload.response.AuthResponse;
import com.air.repository.UserRepository;
import com.air.service.AuthService;
import com.air.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JWTProvider jWTProvider;
    private final CustomUserDetailsService customUserDetailsService;


    // 1. check if user exists by email
    // 2. encode password
    // 3. save user to database
    // 4. generate JWT token
    // 5. return token and user info
    @Override
    public AuthResponse signup(UserDTO request) throws Exception {
        Users existingUser = userRepository.findByEmail(request.getEmail());

        if (existingUser != null) {
            throw new Exception("Email is already registered.");
        }

        if (request.getRole() == UserRole.ROLE_SYSTEM_ADMIN) {
            throw new Exception("You cannot signup as system admin");
        }

        Users newUser = Users.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(request.getRole())
                .fullName(request.getFullName())
                .lastLogin(request.getLastLogin())
                .createdAt(LocalDateTime.now())
                .updateAt(LocalDateTime.now())
                .lastLogin(LocalDateTime.now())
                .build();

        Users savedUser = userRepository.save(newUser);

        Authentication authentication = new UsernamePasswordAuthenticationToken(savedUser.getEmail(), savedUser.getPassword());

        AuthResponse authResponse = getAuthResponse(savedUser, authentication);
        authResponse.setTitle("Welcome " + savedUser.getFullName());
        authResponse.setMessage("Registration Successful!");
        return authResponse;
    }

    @NonNull
    private AuthResponse getAuthResponse(Users user, Authentication authentication) {
        String jwt = jWTProvider.generateToken(authentication, user.getId());

        AuthResponse authResponse = new AuthResponse();
        authResponse.setJwt(jwt);
        authResponse.setUser(UserMapper.toDTO(user));
        return authResponse;
    }

    // 1. load user by email
    // 2. compare password with Bcrypt
    // 3. update last login time
    // 4. generate JWT token
    // 5. return token and user info
    @Override
    public AuthResponse login(String email, String password) throws Exception {
        Authentication authentication = authenticate(email, password);

        Users user = userRepository.findByEmail(email);
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        AuthResponse authResponse = getAuthResponse(authentication, user);
        authResponse.setTitle("Welcome " + user.getFullName());
        authResponse.setMessage("Login Successful!");
        return authResponse;
    }

    @NonNull
    private AuthResponse getAuthResponse(Authentication authentication, Users user) {
        return getAuthResponse(user, authentication);
    }

    private Authentication authenticate(String email, String password) throws Exception {

        UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);

        if (!passwordEncoder.matches(password, userDetails.getPassword())) {
            throw new Exception("Invalid credentials!");
        }

        return new UsernamePasswordAuthenticationToken(userDetails.getUsername(), userDetails.getPassword(), userDetails.getAuthorities());
    }
}
