package com.example.blog.api;

import java.time.LocalDateTime;

public record UserInfoResponse(
        Long id,
        String username,
        String displayName,
        LocalDateTime createdAt
) {
}
