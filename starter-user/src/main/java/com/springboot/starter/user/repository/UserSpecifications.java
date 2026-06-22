package com.springboot.starter.user.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;

import com.springboot.starter.user.client.UserSearchCriteria;
import com.springboot.starter.user.entity.UserJpaEntity;

public final class UserSpecifications {

	private UserSpecifications() {
	}

	public static Specification<UserJpaEntity> search(UserSearchCriteria criteria) {
		return (root, query, builder) -> {
			List<Predicate> predicates = new ArrayList<>();
			predicates.add(builder.isNull(root.get("deletedAt")));

			if (criteria.keyword() != null && !criteria.keyword().isBlank()) {
				String keyword = "%" + criteria.keyword().trim().toLowerCase(Locale.ROOT) + "%";
				predicates.add(builder.or(
						builder.like(builder.lower(root.get("email")), keyword),
						builder.like(builder.lower(root.get("fullName")), keyword)
				));
			}

			if (criteria.role() != null) {
				predicates.add(builder.equal(root.get("role"), criteria.role()));
			}

			if (criteria.active() != null) {
				predicates.add(builder.equal(root.get("active"), criteria.active()));
			}

			return builder.and(predicates.toArray(Predicate[]::new));
		};
	}

}
