package com.springboot.starter.auth.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
		name = "revoked_access_tokens",
		uniqueConstraints = @UniqueConstraint(name = "uk_revoked_access_tokens_token_id", columnNames = "token_id"),
		indexes = @Index(name = "idx_revoked_access_tokens_expires_at", columnList = "expires_at")
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RevokedAccessTokenJpaEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "token_id", nullable = false, length = 80)
	private String tokenId;

	@Column(name = "user_public_id", nullable = false)
	private UUID userPublicId;

	@Column(nullable = false)
	private Instant revokedAt;

	@Column(nullable = false)
	private Instant expiresAt;

	@Column(length = 80)
	private String reason;

	public RevokedAccessTokenJpaEntity(String tokenId, UUID userPublicId, Instant revokedAt, Instant expiresAt, String reason) {
		this.tokenId = tokenId;
		this.userPublicId = userPublicId;
		this.revokedAt = revokedAt;
		this.expiresAt = expiresAt;
		this.reason = reason;
	}

}
