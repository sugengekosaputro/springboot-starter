package com.springboot.starter.user.client;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.springboot.starter.auth.client.CurrentUser;

public interface UserQueryClient {

	Page<UserView> search(UserSearchCriteria criteria, int page, int size, String sort, String direction);

	UserView get(UUID id, CurrentUser actor);

	Optional<UserAuthView> authenticate(String email, String password);

	UserAuthView requireActiveUser(UUID id);

}
