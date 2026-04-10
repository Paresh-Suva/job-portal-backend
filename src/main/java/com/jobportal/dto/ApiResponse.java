package com.jobportal.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;
    private List<String> errors;

    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .errors(null)
                .build();
    }

    public static <T> ApiResponse<T> failure(String message, T data) {
        return failure(message, data, null);
    }

    public static <T> ApiResponse<T> failure(String message, T data, List<String> errors) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .data(data)
                .errors(errors)
                .build();
    }
}

