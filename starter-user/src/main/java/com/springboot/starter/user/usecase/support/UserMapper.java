package com.springboot.starter.user.usecase.support;

import org.springframework.stereotype.Component;

import com.springboot.starter.user.client.UserAuthView;
import com.springboot.starter.user.client.UserView;
import com.springboot.starter.user.entity.UserJpaEntity;

@Component
public class UserMapper {

	public UserView toView(UserJpaEntity user) {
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

	public UserAuthView toAuthView(UserJpaEntity user) {
		return new UserAuthView(
				user.getPublicId(),
				user.getEmail(),
				user.getRole(),
				user.getTokenVersion()
		);
	}

}
