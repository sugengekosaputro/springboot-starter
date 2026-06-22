package com.springboot.starter.user.controller;

import jakarta.validation.constraints.Size;

import com.springboot.starter.user.client.UpdateUserCommand;
import com.springboot.starter.user.client.Role;

public record UpdateUserRequest(
		@Size(max = 120)
		String fullName,
		Role role,
		Boolean active
) {

	public UpdateUserCommand toCommand() {
		return new UpdateUserCommand(fullName, role, active);
	}

}
