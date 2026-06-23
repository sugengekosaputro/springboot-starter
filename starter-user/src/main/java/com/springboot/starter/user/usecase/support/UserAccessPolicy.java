package com.springboot.starter.user.usecase.support;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.springboot.starter.auth.client.CurrentUser;
import com.springboot.starter.shared.exception.ApiException;
import com.springboot.starter.user.client.Role;
import com.springboot.starter.user.client.UpdateUserCommand;

@Component
public class UserAccessPolicy {

	public void requireAdminOrOwner(CurrentUser actor, UUID ownerId) {
		if (actor == null || (!isAdmin(actor) && !actor.userId().equals(ownerId))) {
			throw new ApiException(HttpStatus.FORBIDDEN, "ACCESS_DENIED", "Access denied");
		}
	}

	public boolean isAdmin(CurrentUser actor) {
		return actor != null && actor.hasRole(Role.ADMIN.name());
	}

	public boolean isOwner(CurrentUser actor, UUID ownerId) {
		return actor != null && actor.userId().equals(ownerId);
	}

	public void requireCanUpdate(CurrentUser actor, UUID ownerId, UpdateUserCommand command) {
		boolean admin = isAdmin(actor);
		boolean owner = isOwner(actor, ownerId);
		if (!admin && !owner) {
			throw new ApiException(HttpStatus.FORBIDDEN, "ACCESS_DENIED", "Access denied");
		}
		if (!admin && (command.role() != null || command.active() != null)) {
			throw new ApiException(HttpStatus.FORBIDDEN, "PROFILE_ONLY", "Only administrators can change role or active status");
		}
	}

}
