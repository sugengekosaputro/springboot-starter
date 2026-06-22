package com.springboot.starter.auth.controller;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(
		@NotBlank
		String refreshToken
) {
}
