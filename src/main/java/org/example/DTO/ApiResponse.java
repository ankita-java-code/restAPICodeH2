package org.example.DTO;

public record ApiResponse<T>(Boolean result, String message , T data) {
}
