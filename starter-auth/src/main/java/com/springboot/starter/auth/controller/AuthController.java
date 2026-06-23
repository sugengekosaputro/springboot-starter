package com.springboot.starter.auth.controller;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.springboot.starter.auth.client.CurrentUser;
import com.springboot.starter.auth.service.TokenResponse;
import com.springboot.starter.auth.usecase.ChangePasswordCommandHandler;
import com.springboot.starter.auth.usecase.LoginCommandHandler;
import com.springboot.starter.auth.usecase.LogoutCommandHandler;
import com.springboot.starter.auth.usecase.RefreshTokenCommandHandler;
import com.springboot.starter.shared.response.ApiResponse;
import com.springboot.starter.user.client.UserQueryClient;
import com.springboot.starter.user.client.UserView;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

	private final LoginCommandHandler loginCommandHandler;
	private final RefreshTokenCommandHandler refreshTokenCommandHandler;
	private final LogoutCommandHandler logoutCommandHandler;
	private final ChangePasswordCommandHandler changePasswordCommandHandler;
	private final UserQueryClient userQueryClient;

	@PostMapping("/login")
	public ApiResponse<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
		return ApiResponse.success("Login successful", loginCommandHandler.handle(request.email(), request.password()));
	}

	@PostMapping("/refresh")
	public ApiResponse<TokenResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
		return ApiResponse.success("Token refreshed", refreshTokenCommandHandler.handle(request.refreshToken()));
	}

	@GetMapping("/me")
	public ApiResponse<UserView> me(@AuthenticationPrincipal CurrentUser actor) {
		return ApiResponse.success("Profile retrieved", userQueryClient.get(actor.userId(), actor));
	}

	@PostMapping("/logout")
	public ApiResponse<Void> logout(
			@AuthenticationPrincipal CurrentUser actor,
			@Valid @RequestBody LogoutRequest request
	) {
		logoutCommandHandler.handle(actor, request.refreshToken());
		return ApiResponse.success("Logout successful", null);
	}

	@PostMapping("/change-password")
	public ApiResponse<Void> changePassword(
			@AuthenticationPrincipal CurrentUser actor,
			@Valid @RequestBody ChangePasswordRequest request
	) {
		changePasswordCommandHandler.handle(actor, request.currentPassword(), request.newPassword());
		return ApiResponse.success("Password changed", null);
	}

}
