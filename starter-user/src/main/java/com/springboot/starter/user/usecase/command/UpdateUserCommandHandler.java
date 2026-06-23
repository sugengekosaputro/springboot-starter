package com.springboot.starter.user.usecase.command;

import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.starter.auth.client.AuthSessionClient;
import com.springboot.starter.auth.client.CurrentUser;
import com.springboot.starter.user.client.UpdateUserCommand;
import com.springboot.starter.user.client.UserView;
import com.springboot.starter.user.entity.UserJpaEntity;
import com.springboot.starter.user.usecase.support.UserAccessPolicy;
import com.springboot.starter.user.usecase.support.UserLookup;
import com.springboot.starter.user.usecase.support.UserMapper;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UpdateUserCommandHandler {

	private final UserLookup userLookup;
	private final UserAccessPolicy userAccessPolicy;
	private final AuthSessionClient authSessionClient;
	private final UserMapper userMapper;

	@Transactional
	public UserView handle(UUID id, UpdateUserCommand command, CurrentUser actor) {
		UserJpaEntity user = userLookup.findActiveUser(id);
		userAccessPolicy.requireCanUpdate(actor, id, command);
		boolean admin = userAccessPolicy.isAdmin(actor);
		if (command.fullName() != null && !command.fullName().isBlank()) {
			user.setFullName(command.fullName());
		}
		if (admin && command.role() != null) {
			user.setRole(command.role());
		}
		if (admin && command.active() != null) {
			user.setActive(command.active());
			if (!command.active()) {
				authSessionClient.revokeRefreshTokens(user.getPublicId(), "user_deactivated");
			}
		}
		return userMapper.toView(user);
	}

}
