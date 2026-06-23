package com.springboot.starter.user.usecase;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.springboot.starter.auth.client.CurrentUser;
import com.springboot.starter.user.client.CreateUserCommand;
import com.springboot.starter.user.client.UpdateUserCommand;
import com.springboot.starter.user.client.UserCommandClient;
import com.springboot.starter.user.client.UserView;
import com.springboot.starter.user.usecase.command.ChangeUserPasswordCommandHandler;
import com.springboot.starter.user.usecase.command.CreateUserCommandHandler;
import com.springboot.starter.user.usecase.command.SoftDeleteUserCommandHandler;
import com.springboot.starter.user.usecase.command.UpdateUserCommandHandler;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserCommandService implements UserCommandClient {

	private final CreateUserCommandHandler createUserCommandHandler;
	private final UpdateUserCommandHandler updateUserCommandHandler;
	private final SoftDeleteUserCommandHandler softDeleteUserCommandHandler;
	private final ChangeUserPasswordCommandHandler changeUserPasswordCommandHandler;

	@Override
	public UserView create(CreateUserCommand command) {
		return createUserCommandHandler.handle(command);
	}

	@Override
	public UserView update(UUID id, UpdateUserCommand command, CurrentUser actor) {
		return updateUserCommandHandler.handle(id, command, actor);
	}

	@Override
	public void softDelete(UUID id, CurrentUser actor) {
		softDeleteUserCommandHandler.handle(id, actor);
	}

	@Override
	public UserView changePassword(UUID id, String currentPassword, String newPassword) {
		return changeUserPasswordCommandHandler.handle(id, currentPassword, newPassword);
	}

}
