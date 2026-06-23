package com.springboot.starter.user.usecase.query;

import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.starter.auth.client.CurrentUser;
import com.springboot.starter.user.client.UserView;
import com.springboot.starter.user.entity.UserJpaEntity;
import com.springboot.starter.user.usecase.support.UserAccessPolicy;
import com.springboot.starter.user.usecase.support.UserLookup;
import com.springboot.starter.user.usecase.support.UserMapper;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class GetUserQueryHandler {

	private final UserLookup userLookup;
	private final UserAccessPolicy userAccessPolicy;
	private final UserMapper userMapper;

	@Transactional(readOnly = true)
	public UserView handle(UUID id, CurrentUser actor) {
		UserJpaEntity user = userLookup.findActiveUser(id);
		userAccessPolicy.requireAdminOrOwner(actor, id);
		return userMapper.toView(user);
	}

}
