package com.springboot.starter.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Component;

import com.springboot.starter.auth.config.JwtProperties;
import com.springboot.starter.user.client.UserAuthView;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

	private final JwtEncoder jwtEncoder;
	private final JwtProperties properties;
	private final SecureRandom secureRandom = new SecureRandom();

	public IssuedAccessToken issueAccessToken(UserAuthView user) {
		Instant issuedAt = Instant.now();
		Instant expiresAt = issuedAt.plus(properties.getAccessTokenTtl());
		String tokenId = UUID.randomUUID().toString();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(properties.getIssuer())
				.issuedAt(issuedAt)
				.expiresAt(expiresAt)
				.subject(user.id().toString())
				.id(tokenId)
				.claim("email", user.email())
				.claim("role", user.role().name())
				.claim("token_version", user.tokenVersion())
				.build();
		String token = jwtEncoder
				.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
				.getTokenValue();
		return new IssuedAccessToken(token, tokenId, expiresAt);
	}

	public IssuedRefreshToken issueRefreshToken() {
		byte[] randomBytes = new byte[48];
		secureRandom.nextBytes(randomBytes);
		String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
		return new IssuedRefreshToken(
				rawToken,
				hash(rawToken),
				Instant.now().plus(properties.getRefreshTokenTtl())
		);
	}

	public String hash(String rawToken) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] hashed = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
			return Base64.getUrlEncoder().withoutPadding().encodeToString(hashed);
		}
		catch (NoSuchAlgorithmException ex) {
			throw new IllegalStateException("SHA-256 is not available", ex);
		}
	}

	public record IssuedAccessToken(String token, String tokenId, Instant expiresAt) {
	}

	public record IssuedRefreshToken(String token, String tokenHash, Instant expiresAt) {
	}

}
