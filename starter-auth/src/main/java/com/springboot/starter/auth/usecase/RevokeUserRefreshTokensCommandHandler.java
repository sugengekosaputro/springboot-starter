package com.springboot.starter.auth.usecase;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.starter.auth.entity.RefreshTokenJpaEntity;
import com.springboot.starter.auth.repository.RefreshTokenJpaRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RevokeUserRefreshTokensCommandHandler {

	private final RefreshTokenJpaRepository refreshTokenRepository;

	@Transactional
	public void handle(UUID userPublicId, String reason) {
		Instant now = Instant.now();
		for (RefreshTokenJpaEntity refreshToken : refreshTokenRepository.findAllByUserPublicIdAndRevokedAtIsNull(userPublicId)) {
			if (refreshToken.isActive(now)) {
				refreshToken.revoke(reason, null, now);
			}
		}
	}

}
