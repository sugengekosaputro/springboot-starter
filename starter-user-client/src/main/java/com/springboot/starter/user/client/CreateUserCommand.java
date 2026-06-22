package com.springboot.starter.user.client;

import com.springboot.starter.user.client.Role;

public record CreateUserCommand(
		String email,
		String fullName,
		String password,
		Role role,
		boolean active
) {
}
