package com.example.blog.api;

import java.util.List;

public record HomeResponse(
        long postCount,
        PostResponse featuredPost,
        List<PostResponse> posts
) {
}
