package com.springboot.starter.auth.usecase;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.starter.auth.client.CurrentUser;
import com.springboot.starter.auth.entity.RefreshTokenJpaEntity;
import com.springboot.starter.auth.repository.RefreshTokenJpaRepository;
import com.springboot.starter.auth.service.JwtTokenProvider;
import com.springboot.starter.auth.usecase.support.AccessTokenRevoker;
import com.springboot.starter.shared.exception.ApiException;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class LogoutCommandHandler {

	private final RefreshTokenJpaRepository refreshTokenRepository;
	private final JwtTokenProvider jwtTokenProvider;
	private final AccessTokenRevoker accessTokenRevoker;

	@Transactional
	public void handle(CurrentUser actor, String refreshToken) {
		Instant now = Instant.now();
		String tokenHash = jwtTokenProvider.hash(refreshToken);
		RefreshTokenJpaEntity storedToken = refreshTokenRepository.findByTokenHash(tokenHash)
				.orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));
		if (!storedToken.getUserPublicId().equals(actor.userId())) {
			throw new ApiException(HttpStatus.FORBIDDEN, "ACCESS_DENIED", "Access denied");
		}
		if (storedToken.isActive(now)) {
			storedToken.revoke("logout", null, now);
		}
		accessTokenRevoker.revoke(actor, "logout");
	}

}
