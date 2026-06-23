package com.springboot.starter.auth.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.springboot.starter.auth.client.AuthSessionClient;
import com.springboot.starter.auth.usecase.RevokeUserRefreshTokensCommandHandler;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthSessionService implements AuthSessionClient {

	private final RevokeUserRefreshTokensCommandHandler revokeUserRefreshTokensCommandHandler;

	@Override
	public void revokeRefreshTokens(UUID userPublicId, String reason) {
		revokeUserRefreshTokensCommandHandler.handle(userPublicId, reason);
	}

}
