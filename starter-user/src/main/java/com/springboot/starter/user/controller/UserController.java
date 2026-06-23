package com.springboot.starter.user.controller;

import java.net.URI;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.springboot.starter.auth.client.CurrentUser;
import com.springboot.starter.user.client.UserCommandClient;
import com.springboot.starter.user.client.UserQueryClient;
import com.springboot.starter.user.client.UserSearchCriteria;
import com.springboot.starter.user.client.UserView;
import com.springboot.starter.user.client.Role;
import com.springboot.starter.shared.pagination.PageResponse;
import com.springboot.starter.shared.response.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

	private final UserCommandClient userCommandClient;
	private final UserQueryClient userQueryClient;

	@GetMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ApiResponse<PageResponse<UserView>> search(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size,
			@RequestParam(defaultValue = "createdAt") String sort,
			@RequestParam(defaultValue = "DESC") String direction,
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) Role role,
			@RequestParam(required = false) Boolean active
	) {
		Page<UserView> users = userQueryClient.search(new UserSearchCriteria(keyword, role, active), page, size, sort, direction);
		return ApiResponse.success("Users retrieved", PageResponse.from(users));
	}

	@GetMapping("/{id}")
	public ApiResponse<UserView> get(
			@PathVariable UUID id,
			@AuthenticationPrincipal CurrentUser actor
	) {
		return ApiResponse.success("User retrieved", userQueryClient.get(id, actor));
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiResponse<UserView>> create(@Valid @RequestBody CreateUserRequest request) {
		UserView user = userCommandClient.create(request.toCommand());
		return ResponseEntity
				.created(URI.create("/api/v1/users/" + user.id()))
				.body(ApiResponse.success("User created", user));
	}

	@PutMapping("/{id}")
	public ApiResponse<UserView> replace(
			@PathVariable UUID id,
			@AuthenticationPrincipal CurrentUser actor,
			@Valid @RequestBody UpdateUserRequest request
	) {
		return ApiResponse.success("User updated", userCommandClient.update(id, request.toCommand(), actor));
	}

	@PatchMapping("/{id}")
	public ApiResponse<UserView> update(
			@PathVariable UUID id,
			@AuthenticationPrincipal CurrentUser actor,
			@Valid @RequestBody UpdateUserRequest request
	) {
		return ApiResponse.success("User updated", userCommandClient.update(id, request.toCommand(), actor));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ApiResponse<Void> delete(
			@PathVariable UUID id,
			@AuthenticationPrincipal CurrentUser actor
	) {
		userCommandClient.softDelete(id, actor);
		return ApiResponse.success("User deleted", null);
	}

}
