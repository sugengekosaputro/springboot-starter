package com.springboot.starter.user.usecase.command;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.starter.shared.exception.ApiException;
import com.springboot.starter.user.client.CreateUserCommand;
import com.springboot.starter.user.client.Role;
import com.springboot.starter.user.client.UserView;
import com.springboot.starter.user.entity.UserJpaEntity;
import com.springboot.starter.user.repository.UserJpaRepository;
import com.springboot.starter.user.usecase.support.UserMapper;
import com.springboot.starter.user.usecase.support.UserPasswordPolicy;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CreateUserCommandHandler {

	private final UserJpaRepository userRepository;
	private final UserPasswordPolicy passwordPolicy;
	private final UserMapper userMapper;

	@Transactional
	public UserView handle(CreateUserCommand command) {
		passwordPolicy.validate(command.password());
		String email = UserJpaEntity.normalizeEmail(command.email());
		if (userRepository.existsByEmailIgnoreCaseAndDeletedAtIsNull(email)) {
			throw new ApiException(HttpStatus.CONFLICT, "EMAIL_ALREADY_USED", "Email is already used");
		}
		UserJpaEntity user = new UserJpaEntity(
				email,
				command.fullName(),
				passwordPolicy.encode(command.password()),
				command.role() == null ? Role.USER : command.role(),
				command.active()
		);
		return userMapper.toView(userRepository.save(user));
	}

}
