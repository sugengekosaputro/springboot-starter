package com.springboot.starter.auth.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.starter.auth.client.CurrentUser;
import com.springboot.starter.auth.usecase.support.AccessTokenRevoker;
import com.springboot.starter.user.client.UserCommandClient;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ChangePasswordCommandHandler {

	private final UserCommandClient userCommandClient;
	private final AccessTokenRevoker accessTokenRevoker;

	@Transactional
	public void handle(CurrentUser actor, String currentPassword, String newPassword) {
		userCommandClient.changePassword(actor.userId(), currentPassword, newPassword);
		accessTokenRevoker.revoke(actor, "password_changed");
	}

}
