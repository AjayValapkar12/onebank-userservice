package com.user_service.service;

import com.user_service.config.JwtUtil;
import com.user_service.controller.repquest.LoginRequest;
import com.user_service.controller.repquest.LoginResponse;
import com.user_service.controller.repquest.RefreshTokenRequest;
import com.user_service.controller.repquest.UserSingUpReq;
import com.user_service.exceptions.customs.AccountLocked;
import com.user_service.exceptions.customs.InvalidCredential;
import com.user_service.kafkaproducer.NotificationProducer;
import com.user_service.mapper.UserMapper;
import com.onebank.common.events.NotificationEvent;
import com.user_service.model.User;
import com.user_service.model.UserCredentials;
import com.user_service.model.logs.SignInLogs;
import com.user_service.repository.UserCredentialRepo;
import com.user_service.repository.UserRepository;
import com.user_service.repository.logs.SignInRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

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
    NotificationProducer notificationProducer;
    @Autowired
    RedisService redisService;

    @Autowired
    RedisTemplate redisTemplate;

    @Autowired
    SignInRepository signInRepository;


    private static final int MAX_ATTEMPTS = 5;
    private static final int LOCK_DURATION_MIN = 1;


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
    @Transactional
    public LoginResponse signIn(LoginRequest request, String ipAddress, String deviceType) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        if (isLocked(String.valueOf(user.getId()))){
            throw new AccountLocked("Account is Locked Try After 1 Min.");
        }
        UserCredentials credentials = userCredentialRepo.findByUserId(user.getId())
                .orElseThrow(() -> new UsernameNotFoundException("Credentials not found"));
        if (!passwordEncoder.matches(
                request.getPassword(),
                credentials.getPassword())) {
            int attempts = incrementFailedLoginAttempts(String.valueOf(user.getId()));
            if (attempts > 3){
                lockUserAccount(user);
            }
            throw new InvalidCredential("Invalid Credential");
        }
        resetAttempts(user);
        if (user.getIsUserLocked()){
            user.setIsUserLocked(false);
            userRepository.save(user);
        }
        NotificationEvent event  = new NotificationEvent("Login", "Login ");
        notificationProducer.send(event);
        signInRepository.save(generateLogs(user, ipAddress, deviceType));
        return buildTokenResponse(user);
    }


    private void lockUserAccount(User user){
        try{
            redisTemplate.opsForValue().set(
                    "account_lock:"+user.getId(),
                    "LOCKED",
                    LOCK_DURATION_MIN,
                    TimeUnit.MINUTES
            );
            user.setIsUserLocked(true);
            userRepository.save(user);
        } catch (Exception e){
            log.info("Error occurred while trying to lock user");
        }
    }

    private void resetAttempts(User user){
       redisTemplate.delete("login_attempts:"+user.getId());
    }

    public boolean isLocked(String username) {
        return Boolean.TRUE.equals(redisTemplate.hasKey("account_lock:" + username));
    }

    @Override
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        if (request == null || !StringUtils.hasText(request.getRefreshToken())) {
            throw new InvalidCredential("Refresh token is required");
        }
        String userId = jwtUtil.extractUsername(request.getRefreshToken());
        if (!jwtUtil.isValidRefreshToken(String.valueOf(userId), request.getRefreshToken())) {
            throw new InvalidCredential("Invalid refresh token");
        }


        User user = userRepository.findById(Long.valueOf(userId))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return buildTokenResponse(user);
    }

    private SignInLogs generateLogs(User user, String ipAddress, String deviceType){
        SignInLogs logs = new SignInLogs();
        logs.setUser(user);
        logs.setSignInDate(java.time.LocalDateTime.now());
        logs.setNoOfAttempts(1L);
        logs.setIdAddress(StringUtils.hasText(ipAddress) ? ipAddress : "UNKNOWN");
        logs.setDeviceType(StringUtils.hasText(deviceType) ? deviceType : "UNKNOWN");
        logs.setCreatedBy(user.getUsername());
        logs.setUpdatedBy(user.getUsername());
        return logs;
    }

    private LoginResponse buildTokenResponse(User user) {
        String accessToken = jwtUtil.generateAccessToken(user);
        String refreshToken = jwtUtil.generateRefreshToken(user);
        redisService.save(String.valueOf(user.getId()), refreshToken);
        return new LoginResponse(accessToken, refreshToken);
    }

    private int incrementFailedLoginAttempts(String userId){
        String key = "login_attempts:"+userId;
        Long attempts = redisTemplate.opsForValue().increment(key);
        return attempts.intValue();
    }
}
