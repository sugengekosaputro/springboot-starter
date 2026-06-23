package com.springboot.starter.user.usecase.query;

import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.starter.user.client.UserAuthView;
import com.springboot.starter.user.usecase.support.UserLookup;
import com.springboot.starter.user.usecase.support.UserMapper;
import com.springboot.starter.user.usecase.support.UserPasswordPolicy;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AuthenticateUserQueryHandler {

	private final UserLookup userLookup;
	private final UserPasswordPolicy passwordPolicy;
	private final UserMapper userMapper;

	@Transactional(readOnly = true)
	public Optional<UserAuthView> handle(String email, String password) {
		return userLookup.findByEmailForLogin(email)
				.filter(user -> passwordPolicy.matches(password, user.getPasswordHash()))
				.map(userMapper::toAuthView);
	}

}
