package com.example.blog.api;

import com.example.blog.model.Post;
import com.example.blog.service.PostService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PostApiController {

    private final PostService postService;
    private final SessionUserSupport sessionUserSupport;

    public PostApiController(PostService postService, SessionUserSupport sessionUserSupport) {
        this.postService = postService;
        this.sessionUserSupport = sessionUserSupport;
    }

    @GetMapping("/home")
    public HomeResponse home(HttpSession session) {
        Long userId = sessionUserSupport.currentUserIdOrNull(session);
        List<PostResponse> posts = postService.findVisiblePosts(userId).stream()
                .map(this::toResponse)
                .toList();
        PostResponse featuredPost = posts.isEmpty() ? null : posts.get(0);
        return new HomeResponse(posts.size(), featuredPost, posts);
    }

    @GetMapping("/posts")
    public List<PostResponse> list(HttpSession session) {
        Long userId = sessionUserSupport.currentUserIdOrNull(session);
        return postService.findVisiblePosts(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/posts/{id}")
    public PostResponse detail(@PathVariable Long id, HttpSession session) {
        Long userId = sessionUserSupport.currentUserIdOrNull(session);
        return toResponse(postService.findVisiblePost(id, userId));
    }

    @PostMapping("/posts")
    @ResponseStatus(HttpStatus.CREATED)
    public PostResponse create(@Valid @RequestBody PostRequest request, HttpSession session) {
        Long userId = sessionUserSupport.requiredUserId(session);
        return toResponse(postService.createPost(request, userId));
    }

    @PutMapping("/posts/{id}")
    public PostResponse update(@PathVariable Long id,
                               @Valid @RequestBody PostRequest request,
                               HttpSession session) {
        Long userId = sessionUserSupport.requiredUserId(session);
        return toResponse(postService.updatePost(id, request, userId));
    }

    @DeleteMapping("/posts/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, HttpSession session) {
        Long userId = sessionUserSupport.requiredUserId(session);
        postService.moveToRecycleBin(id, userId);
    }

    @GetMapping("/posts/recycle-bin")
    public List<PostResponse> recycleBin(HttpSession session) {
        Long userId = sessionUserSupport.requiredUserId(session);
        return postService.recycleBinPosts(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @PostMapping("/posts/{id}/restore")
    public PostResponse restore(@PathVariable Long id, HttpSession session) {
        Long userId = sessionUserSupport.requiredUserId(session);
        return toResponse(postService.restorePost(id, userId));
    }

    @DeleteMapping("/posts/{id}/permanent")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void permanentDelete(@PathVariable Long id, HttpSession session) {
        Long userId = sessionUserSupport.requiredUserId(session);
        postService.permanentDelete(id, userId);
    }

    private PostResponse toResponse(Post post) {
        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getSummary(),
                post.getContent(),
                post.getAuthor(),
                post.getCategory(),
                post.getPublishedAt(),
                post.getCoverImage(),
                post.getVisibility(),
                post.getOwnerId(),
                post.getDeleted(),
                post.getDeletedAt()
        );
    }
}
