package com.user_service.controller;

import com.user_service.controller.repquest.LoginRequest;
import com.user_service.controller.repquest.LoginResponse;
import com.user_service.controller.repquest.RefreshTokenRequest;
import com.user_service.controller.repquest.UserSingUpReq;
import com.user_service.model.User;
import com.user_service.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/user")
public class AuthController {


	@Autowired
	AuthService authService;

	@PostMapping("/sign-up")
	public ResponseEntity<Object> registerUser(@RequestBody UserSingUpReq user){
		User response = authService.signUpNewuser(user);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	@PostMapping("/sign-in")
	public ResponseEntity<Object> loginWithPassword(@RequestBody LoginRequest request, HttpServletRequest httpServletRequest){
		LoginResponse response = authService.signIn(
				request,
				extractClientIp(httpServletRequest),
				httpServletRequest.getHeader("User-Agent")
		);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	@PostMapping("/refresh-token")
	public ResponseEntity<Object> refreshToken(@RequestBody RefreshTokenRequest request){
		LoginResponse response = authService.refreshToken(request);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	private String extractClientIp(HttpServletRequest request) {
		String forwardedFor = request.getHeader("X-Forwarded-For");
		if (forwardedFor != null && !forwardedFor.isBlank()) {
			return forwardedFor.split(",")[0].trim();
		}
		return request.getRemoteAddr();
	}
}
