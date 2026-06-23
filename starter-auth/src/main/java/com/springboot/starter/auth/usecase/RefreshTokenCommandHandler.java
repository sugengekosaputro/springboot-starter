package com.springboot.starter.auth.usecase;

import java.time.Instant;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.starter.auth.client.CurrentUser;
import com.springboot.starter.auth.entity.RefreshTokenJpaEntity;
import com.springboot.starter.auth.repository.RefreshTokenJpaRepository;
import com.springboot.starter.auth.service.JwtTokenProvider;
import com.springboot.starter.auth.service.JwtTokenProvider.IssuedAccessToken;
import com.springboot.starter.auth.service.JwtTokenProvider.IssuedRefreshToken;
import com.springboot.starter.auth.service.TokenResponse;
import com.springboot.starter.user.client.UserAuthView;
import com.springboot.starter.user.client.UserQueryClient;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RefreshTokenCommandHandler {

	private final UserQueryClient userQueryClient;
	private final RefreshTokenJpaRepository refreshTokenRepository;
	private final JwtTokenProvider jwtTokenProvider;

	@Transactional
	public TokenResponse handle(String refreshToken) {
		Instant now = Instant.now();
		String tokenHash = jwtTokenProvider.hash(refreshToken);
		RefreshTokenJpaEntity storedToken = refreshTokenRepository.findByTokenHash(tokenHash)
				.orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));
		if (!storedToken.isActive(now)) {
			throw new BadCredentialsException("Invalid refresh token");
		}
		UserAuthView user = userQueryClient.requireActiveUser(storedToken.getUserPublicId());

		IssuedRefreshToken newRefreshToken = jwtTokenProvider.issueRefreshToken();
		storedToken.revoke("rotated", newRefreshToken.tokenHash(), now);
		IssuedAccessToken accessToken = jwtTokenProvider.issueAccessToken(user);
		refreshTokenRepository.save(new RefreshTokenJpaEntity(
				user.id(),
				newRefreshToken.tokenHash(),
				now,
				newRefreshToken.expiresAt()
		));
		return new TokenResponse(
				"Bearer",
				accessToken.token(),
				accessToken.expiresAt(),
				newRefreshToken.token(),
				newRefreshToken.expiresAt(),
				userQueryClient.get(user.id(), new CurrentUser(user.id(), user.email(), user.role().name(), null, null))
		);
	}

}
