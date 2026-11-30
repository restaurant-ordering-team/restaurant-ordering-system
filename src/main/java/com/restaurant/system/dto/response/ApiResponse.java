package com.restaurant.system.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
    public static  <T> ApiResponse<T> success(String message, T data) {
        return  ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data).build();
    }

    public static <T>ApiResponse<T> error(String message){
        return ApiResponse.<T>builder()
                .success(false)
                .message(message).build();
    }
}
