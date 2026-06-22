package com.springboot.starter.auth.client;

import java.time.Instant;
import java.util.UUID;

public record CurrentUser(
		UUID userId,
		String email,
		String role,
		String tokenId,
		Instant tokenExpiresAt
) {

	public boolean hasRole(String expectedRole) {
		return role != null && role.equalsIgnoreCase(expectedRole);
	}

}
