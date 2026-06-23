package com.springboot.starter.user.usecase.support;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.springboot.starter.shared.exception.ApiException;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserPasswordPolicy {

	private final PasswordEncoder passwordEncoder;

	public void validate(String password) {
		if (password == null || password.length() < 8) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "PASSWORD_POLICY", "Password must be at least 8 characters");
		}
	}

	public String encode(String password) {
		return passwordEncoder.encode(password);
	}

	public boolean matches(String rawPassword, String encodedPassword) {
		return passwordEncoder.matches(rawPassword, encodedPassword);
	}

}
