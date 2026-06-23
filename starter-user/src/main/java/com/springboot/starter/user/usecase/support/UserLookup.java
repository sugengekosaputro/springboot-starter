package com.springboot.starter.user.usecase.support;

import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.springboot.starter.shared.exception.ApiException;
import com.springboot.starter.user.entity.UserJpaEntity;
import com.springboot.starter.user.repository.UserJpaRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserLookup {

	private final UserJpaRepository userRepository;

	public UserJpaEntity findActiveUser(UUID id) {
		return userRepository.findByPublicIdAndDeletedAtIsNull(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found"));
	}

	public Optional<UserJpaEntity> findByEmailForLogin(String email) {
		return userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull(UserJpaEntity.normalizeEmail(email))
				.filter(UserJpaEntity::canLogin);
	}

	public Optional<UserJpaEntity> findByIdForLogin(UUID id) {
		return userRepository.findByPublicIdAndDeletedAtIsNull(id)
				.filter(UserJpaEntity::canLogin);
	}

}
