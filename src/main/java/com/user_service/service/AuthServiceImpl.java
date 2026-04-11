package com.user_service.service;

import com.user_service.config.JwtUtil;
import com.user_service.controller.repquest.LoginRequest;
import com.user_service.controller.repquest.LoginResponse;
import com.user_service.controller.repquest.RefreshTokenRequest;
import com.user_service.controller.repquest.UserSingUpReq;
import com.user_service.mapper.UserMapper;
import com.user_service.model.AuditLogs;
import com.user_service.model.User;
import com.user_service.model.UserCredentials;
import com.user_service.model.logs.SignInLogs;
import com.user_service.repository.UserCredentialRepo;
import com.user_service.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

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

    @Autowired
    RedisService redisService;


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

        return buildTokenResponse(user);
    }

    @Override
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        if (request == null || !StringUtils.hasText(request.getRefreshToken())) {
            throw new BadCredentialsException("Refresh token is required");
        }
        String userId = jwtUtil.extractUsername(request.getRefreshToken());
        if (!jwtUtil.isValidRefreshToken(String.valueOf(userId), request.getRefreshToken())) {
            throw new BadCredentialsException("Invalid refresh token");
        }


        User user = userRepository.findById(Long.valueOf(userId))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return buildTokenResponse(user);
    }

    private SignInLogs generateLogs(LoginRequest request,User user){
        SignInLogs logs = new SignInLogs();
        logs.setUser(user);
        return logs;
    }

    private LoginResponse buildTokenResponse(User user) {
        String accessToken = jwtUtil.generateAccessToken(user);
        String refreshToken = jwtUtil.generateRefreshToken(user);
        redisService.save(String.valueOf(user.getId()), refreshToken);
        return new LoginResponse(accessToken, refreshToken);
    }
}
