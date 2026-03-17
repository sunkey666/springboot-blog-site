package com.example.blog.api;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record PostResponse(
        Long id,
        String title,
        String summary,
        String content,
        String author,
        String category,
        LocalDate publishedAt,
        String coverImage,
        String visibility,
        Long ownerId,
        Boolean deleted,
        LocalDateTime deletedAt
) {
}
