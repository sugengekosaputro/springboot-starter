package com.springboot.starter.user.client;

import com.springboot.starter.user.client.Role;

public record UserSearchCriteria(
		String keyword,
		Role role,
		Boolean active
) {
}
