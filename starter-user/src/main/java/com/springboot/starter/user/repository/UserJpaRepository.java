package com.springboot.starter.user.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.springboot.starter.user.entity.UserJpaEntity;

public interface UserJpaRepository extends JpaRepository<UserJpaEntity, Long>, JpaSpecificationExecutor<UserJpaEntity> {

	Optional<UserJpaEntity> findByPublicIdAndDeletedAtIsNull(UUID publicId);

	Optional<UserJpaEntity> findByEmailIgnoreCaseAndDeletedAtIsNull(String email);

	boolean existsByEmailIgnoreCaseAndDeletedAtIsNull(String email);

}
