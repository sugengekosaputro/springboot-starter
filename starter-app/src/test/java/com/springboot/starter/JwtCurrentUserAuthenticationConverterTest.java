package com.springboot.starter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.Proxy;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;

import com.springboot.starter.auth.client.CurrentUser;
import com.springboot.starter.auth.config.JwtCurrentUserAuthenticationConverter;
import com.springboot.starter.auth.repository.RevokedAccessTokenJpaRepository;
import com.springboot.starter.user.client.Role;
import com.springboot.starter.user.client.UserAuthView;
import com.springboot.starter.user.client.UserQueryClient;
import com.springboot.starter.user.client.UserSearchCriteria;
import com.springboot.starter.user.client.UserView;

class JwtCurrentUserAuthenticationConverterTest {

	@Test
	void convertsIntegerTokenVersionClaimToCurrentUser() {
		UUID userId = UUID.randomUUID();
		JwtCurrentUserAuthenticationConverter converter = converterFor(userId, 0L);

		UsernamePasswordAuthenticationToken authentication = converter.convert(jwt(userId, "token-id", 0));

		assertThat(authentication.getPrincipal()).isInstanceOf(CurrentUser.class);
		CurrentUser principal = (CurrentUser) authentication.getPrincipal();
		assertThat(principal.userId()).isEqualTo(userId);
		assertThat(principal.email()).isEqualTo("user@example.com");
		assertThat(authentication.getAuthorities())
				.extracting(GrantedAuthority::getAuthority)
				.containsExactly("ROLE_USER");
	}

	@Test
	void rejectsMissingSubjectAsBadCredentials() {
		JwtCurrentUserAuthenticationConverter converter = converterFor(UUID.randomUUID(), 0L);

		assertThatThrownBy(() -> converter.convert(jwt(null, "token-id", 0)))
				.isInstanceOf(BadCredentialsException.class)
				.hasMessage("JWT subject is missing");
	}

	@Test
	void rejectsNonNumericTokenVersionAsBadCredentials() {
		UUID userId = UUID.randomUUID();
		JwtCurrentUserAuthenticationConverter converter = converterFor(userId, 0L);

		assertThatThrownBy(() -> converter.convert(jwt(userId, "token-id", "0")))
				.isInstanceOf(BadCredentialsException.class)
				.hasMessage("JWT token version is invalid");
	}

	private JwtCurrentUserAuthenticationConverter converterFor(UUID userId, long tokenVersion) {
		UserQueryClient userQueryClient = new StubUserQueryClient(
				new UserAuthView(userId, "user@example.com", Role.USER, tokenVersion)
		);
		RevokedAccessTokenJpaRepository revokedAccessTokenRepository = revokedAccessTokenRepository();
		return new JwtCurrentUserAuthenticationConverter(userQueryClient, revokedAccessTokenRepository);
	}

	private RevokedAccessTokenJpaRepository revokedAccessTokenRepository() {
		return (RevokedAccessTokenJpaRepository) Proxy.newProxyInstance(
				RevokedAccessTokenJpaRepository.class.getClassLoader(),
				new Class<?>[] {RevokedAccessTokenJpaRepository.class},
				(proxy, method, args) -> {
					if ("existsByTokenIdAndExpiresAtAfter".equals(method.getName())) {
						return false;
					}
					throw new UnsupportedOperationException(method.getName());
				}
		);
	}

	private Jwt jwt(UUID subject, String tokenId, Object tokenVersion) {
		Instant issuedAt = Instant.now();
		return Jwt.withTokenValue("token")
				.header("alg", "HS256")
				.issuedAt(issuedAt)
				.expiresAt(issuedAt.plusSeconds(300))
				.subject(subject == null ? null : subject.toString())
				.claim(JwtClaimNames.JTI, tokenId)
				.claim("token_version", tokenVersion)
				.build();
	}

	private record StubUserQueryClient(UserAuthView user) implements UserQueryClient {

		@Override
		public Page<UserView> search(UserSearchCriteria criteria, int page, int size, String sort, String direction) {
			throw new UnsupportedOperationException("search");
		}

		@Override
		public UserView get(UUID id, CurrentUser actor) {
			throw new UnsupportedOperationException("get");
		}

		@Override
		public Optional<UserAuthView> authenticate(String email, String password) {
			throw new UnsupportedOperationException("authenticate");
		}

		@Override
		public UserAuthView requireActiveUser(UUID id) {
			return user;
		}

	}

}
