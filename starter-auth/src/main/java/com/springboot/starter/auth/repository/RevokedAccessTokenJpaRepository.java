package com.springboot.starter.auth.repository;

import java.time.Instant;

import org.springframework.data.jpa.repository.JpaRepository;

import com.springboot.starter.auth.entity.RevokedAccessTokenJpaEntity;

public interface RevokedAccessTokenJpaRepository extends JpaRepository<RevokedAccessTokenJpaEntity, Long> {

	boolean existsByTokenIdAndExpiresAtAfter(String tokenId, Instant now);

	boolean existsByTokenId(String tokenId);

}
