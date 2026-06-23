package com.springboot.starter.user.client;

import java.util.UUID;

import com.springboot.starter.auth.client.CurrentUser;

public interface UserCommandClient {

	UserView create(CreateUserCommand command);

	UserView update(UUID id, UpdateUserCommand command, CurrentUser actor);

	void softDelete(UUID id, CurrentUser actor);

	UserView changePassword(UUID id, String currentPassword, String newPassword);

}
