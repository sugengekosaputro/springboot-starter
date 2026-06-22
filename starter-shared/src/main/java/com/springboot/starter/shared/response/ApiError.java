package com.springboot.starter.shared.response;

public record ApiError(
		String field,
		String code,
		String message
) {

	public static ApiError of(String code, String message) {
		return new ApiError(null, code, message);
	}

	public static ApiError field(String field, String code, String message) {
		return new ApiError(field, code, message);
	}

}
