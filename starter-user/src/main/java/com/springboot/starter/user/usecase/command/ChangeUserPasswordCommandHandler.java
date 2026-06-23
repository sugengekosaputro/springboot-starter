package com.springboot.starter.user.usecase.command;

import java.util.UUID;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.starter.auth.client.AuthSessionClient;
import com.springboot.starter.user.client.UserView;
import com.springboot.starter.user.entity.UserJpaEntity;
import com.springboot.starter.user.usecase.support.UserLookup;
import com.springboot.starter.user.usecase.support.UserMapper;
import com.springboot.starter.user.usecase.support.UserPasswordPolicy;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ChangeUserPasswordCommandHandler {

	private final UserLookup userLookup;
	private final UserPasswordPolicy passwordPolicy;
	private final AuthSessionClient authSessionClient;
	private final UserMapper userMapper;

	@Transactional
	public UserView handle(UUID id, String currentPassword, String newPassword) {
		UserJpaEntity user = userLookup.findActiveUser(id);
		if (!passwordPolicy.matches(currentPassword, user.getPasswordHash())) {
			throw new BadCredentialsException("Invalid current password");
		}
		passwordPolicy.validate(newPassword);
		user.setPasswordHash(passwordPolicy.encode(newPassword));
		user.incrementTokenVersion();
		authSessionClient.revokeRefreshTokens(user.getPublicId(), "password_changed");
		return userMapper.toView(user);
	}

}
