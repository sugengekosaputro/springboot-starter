package com.springboot.starter.user.usecase;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import com.springboot.starter.auth.client.CurrentUser;
import com.springboot.starter.user.client.UserAuthView;
import com.springboot.starter.user.client.UserQueryClient;
import com.springboot.starter.user.client.UserSearchCriteria;
import com.springboot.starter.user.client.UserView;
import com.springboot.starter.user.usecase.query.AuthenticateUserQueryHandler;
import com.springboot.starter.user.usecase.query.GetUserQueryHandler;
import com.springboot.starter.user.usecase.query.RequireActiveUserQueryHandler;
import com.springboot.starter.user.usecase.query.SearchUsersQueryHandler;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserQueryService implements UserQueryClient {

	private final SearchUsersQueryHandler searchUsersQueryHandler;
	private final GetUserQueryHandler getUserQueryHandler;
	private final AuthenticateUserQueryHandler authenticateUserQueryHandler;
	private final RequireActiveUserQueryHandler requireActiveUserQueryHandler;

	@Override
	public Page<UserView> search(UserSearchCriteria criteria, int page, int size, String sort, String direction) {
		return searchUsersQueryHandler.handle(criteria, page, size, sort, direction);
	}

	@Override
	public UserView get(UUID id, CurrentUser actor) {
		return getUserQueryHandler.handle(id, actor);
	}

	@Override
	public Optional<UserAuthView> authenticate(String email, String password) {
		return authenticateUserQueryHandler.handle(email, password);
	}

	@Override
	public UserAuthView requireActiveUser(UUID id) {
		return requireActiveUserQueryHandler.handle(id);
	}

}
