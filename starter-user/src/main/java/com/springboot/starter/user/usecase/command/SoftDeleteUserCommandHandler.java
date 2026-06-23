package com.springboot.starter.user.usecase.command;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.starter.auth.client.AuthSessionClient;
import com.springboot.starter.auth.client.CurrentUser;
import com.springboot.starter.user.entity.UserJpaEntity;
import com.springboot.starter.user.usecase.support.UserLookup;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SoftDeleteUserCommandHandler {

	private final UserLookup userLookup;
	private final AuthSessionClient authSessionClient;

	@Transactional
	public void handle(UUID id, CurrentUser actor) {
		UserJpaEntity user = userLookup.findActiveUser(id);
		user.setActive(false);
		user.markDeleted(actor == null ? null : actor.email(), Instant.now());
		authSessionClient.revokeRefreshTokens(user.getPublicId(), "user_deleted");
	}

}
