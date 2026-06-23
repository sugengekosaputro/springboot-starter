package com.springboot.starter.user.usecase.support;

import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
public class UserPageRequestFactory {

	private static final int MAX_PAGE_SIZE = 100;
	private static final Map<String, String> SORT_FIELDS = Map.of(
			"email", "email",
			"fullName", "fullName",
			"role", "role",
			"active", "active",
			"createdAt", "createdAt",
			"updatedAt", "updatedAt"
	);

	public Pageable create(int page, int size, String sort, String direction) {
		return PageRequest.of(
				Math.max(page, 0),
				Math.max(1, Math.min(size, MAX_PAGE_SIZE)),
				Sort.by(resolveDirection(direction), resolveSort(sort))
		);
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

}
