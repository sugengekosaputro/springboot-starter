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

import com.springboot.starter.shared.audit.AuditableEntity;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
		name = "user_refresh_tokens",
		uniqueConstraints = @UniqueConstraint(name = "uk_refresh_tokens_hash", columnNames = "token_hash"),
		indexes = {
				@Index(name = "idx_refresh_tokens_user_public_id", columnList = "user_public_id"),
				@Index(name = "idx_refresh_tokens_expires_at", columnList = "expires_at"),
				@Index(name = "idx_refresh_tokens_revoked_at", columnList = "revoked_at")
		}
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshTokenJpaEntity extends AuditableEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_public_id", nullable = false)
	private UUID userPublicId;

	@Column(name = "token_hash", nullable = false, length = 96)
	private String tokenHash;

	@Column(nullable = false)
	private Instant issuedAt;

	@Column(nullable = false)
	private Instant expiresAt;

	private Instant revokedAt;

	@Column(length = 80)
	private String revokedReason;

	@Column(length = 96)
	private String replacedByTokenHash;

	public RefreshTokenJpaEntity(UUID userPublicId, String tokenHash, Instant issuedAt, Instant expiresAt) {
		this.userPublicId = userPublicId;
		this.tokenHash = tokenHash;
		this.issuedAt = issuedAt;
		this.expiresAt = expiresAt;
	}

	public boolean isActive(Instant now) {
		return revokedAt == null && expiresAt.isAfter(now);
	}

	public void revoke(String reason, String replacedByTokenHash, Instant revokedAt) {
		this.revokedAt = revokedAt;
		this.revokedReason = reason;
		this.replacedByTokenHash = replacedByTokenHash;
	}

}
