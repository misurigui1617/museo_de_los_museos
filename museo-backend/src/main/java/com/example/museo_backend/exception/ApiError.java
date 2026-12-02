package com.example.museo_backend.exception;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;

public record ApiError(int status, String error, String message) {
	public static ApiError of(HttpStatus status, String message) {
		String title = Arrays.stream(status.name().split("_"))
				.map(word -> word.substring(0, 1)
						+ word.substring(1).toLowerCase(Locale.ROOT))
				.collect(Collectors.joining(" "));
		return new ApiError(status.value(), title, message);
	}
}
