package com.springboot.starter.auth.service;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.starter.auth.client.CurrentUser;
import com.springboot.starter.auth.entity.RefreshTokenJpaEntity;
import com.springboot.starter.auth.entity.RevokedAccessTokenJpaEntity;
import com.springboot.starter.auth.repository.RefreshTokenJpaRepository;
import com.springboot.starter.auth.repository.RevokedAccessTokenJpaRepository;
import com.springboot.starter.auth.service.JwtTokenProvider.IssuedAccessToken;
import com.springboot.starter.auth.service.JwtTokenProvider.IssuedRefreshToken;
import com.springboot.starter.shared.exception.ApiException;
import com.springboot.starter.user.client.UserAuthView;
import com.springboot.starter.user.client.UserClient;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final UserClient userClient;
	private final RefreshTokenJpaRepository refreshTokenRepository;
	private final RevokedAccessTokenJpaRepository revokedAccessTokenRepository;
	private final JwtTokenProvider jwtTokenProvider;

	@Transactional
	public TokenResponse login(String email, String password) {
		UserAuthView user = userClient.authenticate(email, password)
				.orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
		return issueTokenPair(user);
	}

	@Transactional
	public TokenResponse refresh(String refreshToken) {
		Instant now = Instant.now();
		String tokenHash = jwtTokenProvider.hash(refreshToken);
		RefreshTokenJpaEntity storedToken = refreshTokenRepository.findByTokenHash(tokenHash)
				.orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));
		if (!storedToken.isActive(now)) {
			throw new BadCredentialsException("Invalid refresh token");
		}
		UserAuthView user = userClient.requireActiveUser(storedToken.getUserPublicId());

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
				userClient.get(user.id(), new CurrentUser(user.id(), user.email(), user.role().name(), null, null))
		);
	}

	@Transactional
	public void logout(CurrentUser actor, String refreshToken) {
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
		revokeAccessToken(actor, "logout");
	}

	@Transactional
	public void changePassword(CurrentUser actor, String currentPassword, String newPassword) {
		userClient.changePassword(actor.userId(), currentPassword, newPassword);
		revokeAccessToken(actor, "password_changed");
	}

	private TokenResponse issueTokenPair(UserAuthView user) {
		Instant now = Instant.now();
		IssuedAccessToken accessToken = jwtTokenProvider.issueAccessToken(user);
		IssuedRefreshToken refreshToken = jwtTokenProvider.issueRefreshToken();
		refreshTokenRepository.save(new RefreshTokenJpaEntity(
				user.id(),
				refreshToken.tokenHash(),
				now,
				refreshToken.expiresAt()
		));
		return new TokenResponse(
				"Bearer",
				accessToken.token(),
				accessToken.expiresAt(),
				refreshToken.token(),
				refreshToken.expiresAt(),
				userClient.get(user.id(), new CurrentUser(user.id(), user.email(), user.role().name(), null, null))
		);
	}

	private void revokeAccessToken(CurrentUser actor, String reason) {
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
