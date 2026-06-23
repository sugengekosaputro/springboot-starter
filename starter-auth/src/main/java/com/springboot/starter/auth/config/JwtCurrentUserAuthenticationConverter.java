package com.springboot.starter.auth.config;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import com.springboot.starter.auth.client.CurrentUser;
import com.springboot.starter.auth.repository.RevokedAccessTokenJpaRepository;
import com.springboot.starter.user.client.UserAuthView;
import com.springboot.starter.user.client.UserQueryClient;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtCurrentUserAuthenticationConverter implements Converter<Jwt, UsernamePasswordAuthenticationToken> {

	private final UserQueryClient userQueryClient;
	private final RevokedAccessTokenJpaRepository revokedAccessTokenRepository;

	@Override
	public UsernamePasswordAuthenticationToken convert(Jwt jwt) {
		String tokenId = jwt.getId();
		if (tokenId == null || tokenId.isBlank()) {
			throw new BadCredentialsException("JWT id is missing");
		}
		if (revokedAccessTokenRepository.existsByTokenIdAndExpiresAtAfter(tokenId, Instant.now())) {
			throw new BadCredentialsException("JWT has been revoked");
		}

		UUID publicId = parsePublicId(jwt.getSubject());
		UserAuthView user = userQueryClient.requireActiveUser(publicId);
		long tokenVersion = readTokenVersion(jwt);
		if (tokenVersion != user.tokenVersion()) {
			throw new BadCredentialsException("JWT has been superseded");
		}

		CurrentUser principal = new CurrentUser(
				user.id(),
				user.email(),
				user.role().name(),
				tokenId,
				jwt.getExpiresAt()
		);
		List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + user.role().name()));
		return new UsernamePasswordAuthenticationToken(principal, jwt, authorities);
	}

	private UUID parsePublicId(String subject) {
		if (subject == null || subject.isBlank()) {
			throw new BadCredentialsException("JWT subject is missing");
		}
		try {
			return UUID.fromString(subject);
		}
		catch (IllegalArgumentException ex) {
			throw new BadCredentialsException("JWT subject is invalid", ex);
		}
	}

	private long readTokenVersion(Jwt jwt) {
		Object tokenVersion = jwt.getClaim("token_version");
		if (tokenVersion instanceof Number number) {
			return number.longValue();
		}
		throw new BadCredentialsException("JWT token version is invalid");
	}

}
