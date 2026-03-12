package com.user_service.service;

import com.user_service.controller.repquest.LoginRequest;
import com.user_service.controller.repquest.LoginResponse;
import com.user_service.controller.repquest.UserSingUpReq;
import com.user_service.model.User;

import lombok.RequiredArgsConstructor;

import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Service;


public interface AuthService {

    User signUpNewuser(UserSingUpReq user);

    LoginResponse signIn(LoginRequest request);
}
