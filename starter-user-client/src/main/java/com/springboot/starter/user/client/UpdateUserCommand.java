package com.springboot.starter.user.client;

import com.springboot.starter.user.client.Role;

public record UpdateUserCommand(
		String fullName,
		Role role,
		Boolean active
) {
}
