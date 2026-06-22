package com.springboot.starter.auth.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.starter.auth.client.AuthSessionClient;
import com.springboot.starter.auth.entity.RefreshTokenJpaEntity;
import com.springboot.starter.auth.repository.RefreshTokenJpaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthSessionService implements AuthSessionClient {

	private final RefreshTokenJpaRepository refreshTokenRepository;

	@Override
	@Transactional
	public void revokeRefreshTokens(UUID userPublicId, String reason) {
		Instant now = Instant.now();
		for (RefreshTokenJpaEntity refreshToken : refreshTokenRepository.findAllByUserPublicIdAndRevokedAtIsNull(userPublicId)) {
			if (refreshToken.isActive(now)) {
				refreshToken.revoke(reason, null, now);
			}
		}
	}

}
