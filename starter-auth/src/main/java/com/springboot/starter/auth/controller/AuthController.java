package com.springboot.starter.auth.controller;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.springboot.starter.auth.service.AuthService;
import com.springboot.starter.auth.service.TokenResponse;
import com.springboot.starter.shared.response.ApiResponse;
import com.springboot.starter.auth.client.CurrentUser;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;

	@PostMapping("/login")
	public ApiResponse<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
		return ApiResponse.success("Login successful", authService.login(request.email(), request.password()));
	}

	@PostMapping("/refresh")
	public ApiResponse<TokenResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
		return ApiResponse.success("Token refreshed", authService.refresh(request.refreshToken()));
	}

	@PostMapping("/logout")
	public ApiResponse<Void> logout(
			@AuthenticationPrincipal CurrentUser actor,
			@Valid @RequestBody LogoutRequest request
	) {
		authService.logout(actor, request.refreshToken());
		return ApiResponse.success("Logout successful", null);
	}

	@PostMapping("/change-password")
	public ApiResponse<Void> changePassword(
			@AuthenticationPrincipal CurrentUser actor,
			@Valid @RequestBody ChangePasswordRequest request
	) {
		authService.changePassword(actor, request.currentPassword(), request.newPassword());
		return ApiResponse.success("Password changed", null);
	}

}
