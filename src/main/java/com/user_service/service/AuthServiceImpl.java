package com.user_service.service;

import com.user_service.config.JwtUtil;
import com.user_service.controller.repquest.LoginRequest;
import com.user_service.controller.repquest.LoginResponse;
import com.user_service.controller.repquest.UserSingUpReq;
import com.user_service.mapper.UserMapper;
import com.user_service.model.AuditLogs;
import com.user_service.model.User;
import com.user_service.model.UserCredentials;
import com.user_service.model.logs.SignInLogs;
import com.user_service.repository.UserCredentialRepo;
import com.user_service.repository.UserRepository;
import com.user_service.repository.logs.SignInRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    UserRepository userRepository;

    @Autowired
    UserCredentialRepo userCredentialRepo;
    @Autowired
    UserMapper userMapper;
    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    JwtUtil jwtUtil;


    @Override
    @Transactional
    public User signUpNewuser(UserSingUpReq req) {
        try {
            User user = userMapper.mapUser(req);
            User savedUser = userRepository.save(user);
            UserCredentials credentials = new UserCredentials();
            credentials.setUsername(req.getUsername());
            credentials.setPassword(passwordEncoder.encode(req.getPassword()));
            credentials.setUser(savedUser);
            userCredentialRepo.save(credentials);
            return savedUser;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public LoginResponse signIn(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        UserCredentials credentials = userCredentialRepo.findByUserId(user.getId())
                .orElseThrow(() -> new UsernameNotFoundException("Credentials not found"));
        if (!passwordEncoder.matches(
                request.getPassword(),
                credentials.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(user.getUsername());
        return new LoginResponse(token);
    }
}
