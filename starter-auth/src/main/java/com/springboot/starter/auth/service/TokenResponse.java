package com.springboot.starter.auth.service;

import java.time.Instant;

import com.springboot.starter.user.client.UserView;

public record TokenResponse(
		String tokenType,
		String accessToken,
		Instant accessTokenExpiresAt,
		String refreshToken,
		Instant refreshTokenExpiresAt,
		UserView user
) {
}
