package com.springboot.starter.user.controller;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.springboot.starter.user.client.CreateUserCommand;
import com.springboot.starter.user.client.Role;

public record CreateUserRequest(
		@NotBlank
		@Email
		String email,

		@NotBlank
		@Size(max = 120)
		String fullName,

		@NotBlank
		@Size(min = 8)
		String password,

		@NotNull
		Role role,

		Boolean active
) {

	public CreateUserCommand toCommand() {
		return new CreateUserCommand(email, fullName, password, role, active == null || active);
	}

}
