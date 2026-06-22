package com.springboot.starter.user.client;

import java.util.UUID;

public record UserAuthView(
		UUID id,
		String email,
		Role role,
		long tokenVersion
) {
}
