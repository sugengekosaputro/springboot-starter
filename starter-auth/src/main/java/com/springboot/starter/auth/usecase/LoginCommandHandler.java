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
public class LoginCommandHandler {

	private final UserQueryClient userQueryClient;
	private final RefreshTokenJpaRepository refreshTokenRepository;
	private final JwtTokenProvider jwtTokenProvider;

	@Transactional
	public TokenResponse handle(String email, String password) {
		UserAuthView user = userQueryClient.authenticate(email, password)
				.orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
		return issueTokenPair(user);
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
				userQueryClient.get(user.id(), new CurrentUser(user.id(), user.email(), user.role().name(), null, null))
		);
	}

}
