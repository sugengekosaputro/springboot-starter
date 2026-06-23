package com.springboot.starter.user.usecase.query;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.starter.user.client.UserSearchCriteria;
import com.springboot.starter.user.client.UserView;
import com.springboot.starter.user.repository.UserJpaRepository;
import com.springboot.starter.user.repository.UserSpecifications;
import com.springboot.starter.user.usecase.support.UserMapper;
import com.springboot.starter.user.usecase.support.UserPageRequestFactory;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SearchUsersQueryHandler {

	private final UserJpaRepository userRepository;
	private final UserPageRequestFactory pageRequestFactory;
	private final UserMapper userMapper;

	@Transactional(readOnly = true)
	public Page<UserView> handle(UserSearchCriteria criteria, int page, int size, String sort, String direction) {
		Pageable pageable = pageRequestFactory.create(page, size, sort, direction);
		return userRepository.findAll(UserSpecifications.search(criteria), pageable).map(userMapper::toView);
	}

}
