package com.springboot.starter.user.client;

import java.time.Instant;
import java.util.UUID;

public record UserView(
		UUID id,
		String email,
		String fullName,
		Role role,
		boolean active,
		Instant createdAt,
		Instant updatedAt,
		Instant deletedAt
) {
}
