package com.user_service.service;

import com.user_service.controller.repquest.LoginRequest;
import com.user_service.controller.repquest.LoginResponse;
import com.user_service.controller.repquest.RefreshTokenRequest;
import com.user_service.controller.repquest.UserSingUpReq;
import com.user_service.model.User;


public interface AuthService {

    User signUpNewuser(UserSingUpReq user);

    LoginResponse signIn(LoginRequest request, String ipAddress, String deviceType);

    LoginResponse refreshToken(RefreshTokenRequest request);
}
