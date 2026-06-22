package com.springboot.starter.shared.pagination;

public record PageMetadata(
		int page,
		int size,
		long totalElements,
		int totalPages,
		boolean first,
		boolean last
) {
}
