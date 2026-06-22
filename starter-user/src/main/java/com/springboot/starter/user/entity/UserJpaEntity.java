package com.springboot.starter.user.entity;

import java.util.Locale;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import com.springboot.starter.user.client.Role;
import com.springboot.starter.shared.audit.AuditableEntity;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
		name = "users",
		uniqueConstraints = {
				@UniqueConstraint(name = "uk_users_public_id", columnNames = "public_id"),
				@UniqueConstraint(name = "uk_users_email", columnNames = "email")
		},
		indexes = {
				@Index(name = "idx_users_role", columnList = "role"),
				@Index(name = "idx_users_active", columnList = "active"),
				@Index(name = "idx_users_deleted_at", columnList = "deleted_at")
		}
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserJpaEntity extends AuditableEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "public_id", nullable = false, updatable = false)
	private UUID publicId = UUID.randomUUID();

	@Column(nullable = false, length = 150)
	private String email;

	@Column(nullable = false, length = 120)
	private String fullName;

	@Column(nullable = false)
	@Setter
	private String passwordHash;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	@Setter
	private Role role;

	@Column(nullable = false)
	@Setter
	private boolean active = true;

	@Column(nullable = false)
	private long tokenVersion = 0;

	public UserJpaEntity(String email, String fullName, String passwordHash, Role role, boolean active) {
		setEmail(email);
		setFullName(fullName);
		this.passwordHash = passwordHash;
		this.role = role;
		this.active = active;
	}

	@PrePersist
	void ensurePublicId() {
		if (publicId == null) {
			publicId = UUID.randomUUID();
		}
	}

	public void setEmail(String email) {
		this.email = normalizeEmail(email);
	}

	public void setFullName(String fullName) {
		this.fullName = fullName == null ? null : fullName.trim();
	}

	public void incrementTokenVersion() {
		tokenVersion++;
	}

	public boolean canLogin() {
		return active && !isDeleted();
	}

	public static String normalizeEmail(String email) {
		return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
	}

}
