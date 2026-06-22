package com.springboot.starter.shared.response;

import java.time.Instant;
import java.util.List;

public record ApiResponse<T>(
		boolean success,
		String message,
		T data,
		Object meta,
		List<ApiError> errors,
		Instant timestamp
) {

	public static <T> ApiResponse<T> success(String message, T data) {
		return new ApiResponse<>(true, message, data, null, List.of(), Instant.now());
	}

	public static <T> ApiResponse<T> success(String message, T data, Object meta) {
		return new ApiResponse<>(true, message, data, meta, List.of(), Instant.now());
	}

	public static ApiResponse<Void> error(String message, ApiError error) {
		return error(message, List.of(error));
	}

	public static ApiResponse<Void> error(String message, List<ApiError> errors) {
		return new ApiResponse<>(false, message, null, null, errors, Instant.now());
	}

}
