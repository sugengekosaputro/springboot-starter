package com.springboot.starter.user.usecase.query;

import java.util.UUID;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.starter.user.client.UserAuthView;
import com.springboot.starter.user.usecase.support.UserLookup;
import com.springboot.starter.user.usecase.support.UserMapper;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RequireActiveUserQueryHandler {

	private final UserLookup userLookup;
	private final UserMapper userMapper;

	@Transactional(readOnly = true)
	public UserAuthView handle(UUID id) {
		return userLookup.findByIdForLogin(id)
				.map(userMapper::toAuthView)
				.orElseThrow(() -> new BadCredentialsException("User is not active"));
	}

}
