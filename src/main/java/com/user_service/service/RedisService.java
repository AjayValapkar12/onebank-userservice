package com.user_service.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class RedisService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    // Save refresh token
    public void save(String username, String refreshToken) {
        redisTemplate.opsForValue()
                .set(username, refreshToken, 7, TimeUnit.DAYS);
    }

    // Validate
    public boolean isValid(String username, String refreshToken) {
        String stored = redisTemplate.opsForValue().get(username);
        return refreshToken.equals(stored);
    }

    // Delete (logout)
    public void delete(String username) {
        redisTemplate.delete(username);
    }
}