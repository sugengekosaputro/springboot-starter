package com.springboot.starter.user.service;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.starter.auth.client.AuthSessionClient;
import com.springboot.starter.auth.client.CurrentUser;
import com.springboot.starter.shared.exception.ApiException;
import com.springboot.starter.user.client.CreateUserCommand;
import com.springboot.starter.user.client.Role;
import com.springboot.starter.user.client.UpdateUserCommand;
import com.springboot.starter.user.client.UserAuthView;
import com.springboot.starter.user.client.UserClient;
import com.springboot.starter.user.client.UserSearchCriteria;
import com.springboot.starter.user.client.UserView;
import com.springboot.starter.user.entity.UserJpaEntity;
import com.springboot.starter.user.repository.UserJpaRepository;
import com.springboot.starter.user.repository.UserSpecifications;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService implements UserClient {

	private static final int MAX_PAGE_SIZE = 100;
	private static final Map<String, String> SORT_FIELDS = Map.of(
			"email", "email",
			"fullName", "fullName",
			"role", "role",
			"active", "active",
			"createdAt", "createdAt",
			"updatedAt", "updatedAt"
	);

	private final UserJpaRepository userRepository;
	private final AuthSessionClient authSessionClient;
	private final PasswordEncoder passwordEncoder;

	@Override
	@Transactional(readOnly = true)
	public Page<UserView> search(UserSearchCriteria criteria, int page, int size, String sort, String direction) {
		Pageable pageable = PageRequest.of(
				Math.max(page, 0),
				Math.max(1, Math.min(size, MAX_PAGE_SIZE)),
				Sort.by(resolveDirection(direction), resolveSort(sort))
		);
		return userRepository.findAll(UserSpecifications.search(criteria), pageable).map(this::toView);
	}

	@Override
	@Transactional(readOnly = true)
	public UserView get(UUID id, CurrentUser actor) {
		UserJpaEntity user = findActiveUser(id);
		requireAdminOrOwner(actor, id);
		return toView(user);
	}

	@Override
	@Transactional
	public UserView create(CreateUserCommand command) {
		validatePassword(command.password());
		String email = UserJpaEntity.normalizeEmail(command.email());
		if (userRepository.existsByEmailIgnoreCaseAndDeletedAtIsNull(email)) {
			throw new ApiException(HttpStatus.CONFLICT, "EMAIL_ALREADY_USED", "Email is already used");
		}
		UserJpaEntity user = new UserJpaEntity(
				email,
				command.fullName(),
				passwordEncoder.encode(command.password()),
				command.role() == null ? Role.USER : command.role(),
				command.active()
		);
		return toView(userRepository.save(user));
	}

	@Override
	@Transactional
	public UserView update(UUID id, UpdateUserCommand command, CurrentUser actor) {
		UserJpaEntity user = findActiveUser(id);
		boolean admin = actor != null && actor.hasRole(Role.ADMIN.name());
		boolean owner = actor != null && actor.userId().equals(id);
		if (!admin && !owner) {
			throw new ApiException(HttpStatus.FORBIDDEN, "ACCESS_DENIED", "Access denied");
		}
		if (!admin && (command.role() != null || command.active() != null)) {
			throw new ApiException(HttpStatus.FORBIDDEN, "PROFILE_ONLY", "Only administrators can change role or active status");
		}
		if (command.fullName() != null && !command.fullName().isBlank()) {
			user.setFullName(command.fullName());
		}
		if (admin && command.role() != null) {
			user.setRole(command.role());
		}
		if (admin && command.active() != null) {
			user.setActive(command.active());
			if (!command.active()) {
				authSessionClient.revokeRefreshTokens(user.getPublicId(), "user_deactivated");
			}
		}
		return toView(user);
	}

	@Override
	@Transactional
	public void softDelete(UUID id, CurrentUser actor) {
		UserJpaEntity user = findActiveUser(id);
		user.setActive(false);
		user.markDeleted(actor == null ? null : actor.email(), Instant.now());
		authSessionClient.revokeRefreshTokens(user.getPublicId(), "user_deleted");
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<UserAuthView> authenticate(String email, String password) {
		return userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull(UserJpaEntity.normalizeEmail(email))
				.filter(UserJpaEntity::canLogin)
				.filter(user -> passwordEncoder.matches(password, user.getPasswordHash()))
				.map(this::toAuthView);
	}

	@Override
	@Transactional(readOnly = true)
	public UserAuthView requireActiveUser(UUID id) {
		return userRepository.findByPublicIdAndDeletedAtIsNull(id)
				.filter(UserJpaEntity::canLogin)
				.map(this::toAuthView)
				.orElseThrow(() -> new BadCredentialsException("User is not active"));
	}

	@Override
	@Transactional
	public UserView changePassword(UUID id, String currentPassword, String newPassword) {
		UserJpaEntity user = findActiveUser(id);
		if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
			throw new BadCredentialsException("Invalid current password");
		}
		validatePassword(newPassword);
		user.setPasswordHash(passwordEncoder.encode(newPassword));
		user.incrementTokenVersion();
		authSessionClient.revokeRefreshTokens(user.getPublicId(), "password_changed");
		return toView(user);
	}

	private UserJpaEntity findActiveUser(UUID id) {
		return userRepository.findByPublicIdAndDeletedAtIsNull(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found"));
	}

	private void validatePassword(String password) {
		if (password == null || password.length() < 8) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "PASSWORD_POLICY", "Password must be at least 8 characters");
		}
	}

	private void requireAdminOrOwner(CurrentUser actor, UUID ownerId) {
		if (actor == null || (!actor.hasRole(Role.ADMIN.name()) && !actor.userId().equals(ownerId))) {
			throw new ApiException(HttpStatus.FORBIDDEN, "ACCESS_DENIED", "Access denied");
		}
	}

	private Sort.Direction resolveDirection(String direction) {
		return "ASC".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
	}

	private String resolveSort(String sort) {
		if (sort == null || sort.isBlank()) {
			return "createdAt";
		}
		return SORT_FIELDS.getOrDefault(sort, "createdAt");
	}

	private UserView toView(UserJpaEntity user) {
		return new UserView(
				user.getPublicId(),
				user.getEmail(),
				user.getFullName(),
				user.getRole(),
				user.isActive(),
				user.getCreatedAt(),
				user.getUpdatedAt(),
				user.getDeletedAt()
		);
	}

	private UserAuthView toAuthView(UserJpaEntity user) {
		return new UserAuthView(
				user.getPublicId(),
				user.getEmail(),
				user.getRole(),
				user.getTokenVersion()
		);
	}

}
