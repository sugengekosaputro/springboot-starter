package com.springboot.starter.auth.usecase.support;

import java.time.Instant;

import org.springframework.stereotype.Component;

import com.springboot.starter.auth.client.CurrentUser;
import com.springboot.starter.auth.entity.RevokedAccessTokenJpaEntity;
import com.springboot.starter.auth.repository.RevokedAccessTokenJpaRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AccessTokenRevoker {

	private final RevokedAccessTokenJpaRepository revokedAccessTokenRepository;

	public void revoke(CurrentUser actor, String reason) {
		if (actor.tokenId() == null || actor.tokenExpiresAt() == null || !actor.tokenExpiresAt().isAfter(Instant.now())) {
			return;
		}
		if (!revokedAccessTokenRepository.existsByTokenId(actor.tokenId())) {
			revokedAccessTokenRepository.save(new RevokedAccessTokenJpaEntity(
					actor.tokenId(),
					actor.userId(),
					Instant.now(),
					actor.tokenExpiresAt(),
					reason
			));
		}
	}

}
