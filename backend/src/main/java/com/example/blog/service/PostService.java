package com.example.blog.service;

import com.example.blog.api.PostRequest;
import com.example.blog.api.UnauthorizedException;
import com.example.blog.model.Post;
import com.example.blog.repository.PostRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PostService {

    private static final String DEFAULT_COVER = "https://images.unsplash.com/photo-1499750310107-5fef28a66643?auto=format&fit=crop&w=1200&q=80";

    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public List<Post> findAllPosts() {
        return postRepository.findPublicVisiblePosts();
    }

    public List<Post> findVisiblePosts(Long userId) {
        if (userId == null) {
            return postRepository.findPublicVisiblePosts();
        }
        return postRepository.findVisiblePostsForUser(userId);
    }

    public Post findPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("文章不存在: " + id));
    }

    public Post findVisiblePost(Long id, Long userId) {
        Post post = findPost(id);
        if (Boolean.TRUE.equals(post.getDeleted())) {
            throw new IllegalArgumentException("文章不存在: " + id);
        }
        if (canView(post, userId)) {
            return post;
        }
        throw new UnauthorizedException("无权访问该文章");
    }

    public Post createPost(PostRequest request, Long ownerId) {
        Post post = new Post();
        post.setTitle(request.getTitle().trim());
        post.setSummary(request.getSummary().trim());
        post.setContent(request.getContent().trim());
        post.setAuthor(request.getAuthor().trim());
        post.setCategory(request.getCategory().trim());
        post.setCoverImage(resolveCover(request.getCoverImage()));
        post.setOwnerId(ownerId);
        post.setVisibility(resolveVisibility(request.getVisibility()));
        post.setDeleted(false);
        post.setDeletedAt(null);
        return postRepository.save(post);
    }

    public Post updatePost(Long id, PostRequest request, Long ownerId) {
        Post post = ownedPost(id, ownerId);
        if (Boolean.TRUE.equals(post.getDeleted())) {
            throw new IllegalArgumentException("文章已在回收站中，无法编辑");
        }
        post.setTitle(request.getTitle().trim());
        post.setSummary(request.getSummary().trim());
        post.setContent(request.getContent().trim());
        post.setAuthor(request.getAuthor().trim());
        post.setCategory(request.getCategory().trim());
        post.setCoverImage(resolveCover(request.getCoverImage()));
        post.setVisibility(resolveVisibility(request.getVisibility()));
        return postRepository.save(post);
    }

    public void moveToRecycleBin(Long id, Long ownerId) {
        Post post = ownedPost(id, ownerId);
        if (Boolean.TRUE.equals(post.getDeleted())) {
            return;
        }
        post.setDeleted(true);
        post.setDeletedAt(LocalDateTime.now());
        postRepository.save(post);
    }

    public List<Post> recycleBinPosts(Long ownerId) {
        return postRepository.findAllByOwnerIdAndDeletedTrueOrderByDeletedAtDescIdDesc(ownerId);
    }

    public Post restorePost(Long id, Long ownerId) {
        Post post = ownedPost(id, ownerId);
        if (!Boolean.TRUE.equals(post.getDeleted())) {
            return post;
        }
        post.setDeleted(false);
        post.setDeletedAt(null);
        return postRepository.save(post);
    }

    public void permanentDelete(Long id, Long ownerId) {
        Post post = ownedPost(id, ownerId);
        postRepository.delete(post);
    }

    public long countPosts() {
        return postRepository.count();
    }

    private String resolveCover(String coverImage) {
        if (coverImage == null || coverImage.isBlank()) {
            return DEFAULT_COVER;
        }
        return coverImage.trim();
    }

    private String resolveVisibility(String visibility) {
        if (visibility == null || visibility.isBlank()) {
            return "PUBLIC";
        }
        return visibility.trim().toUpperCase();
    }

    private boolean canView(Post post, Long userId) {
        if (post.getOwnerId() == null) {
            return true;
        }

        String visibility = post.getVisibility();
        if (visibility == null || "PUBLIC".equalsIgnoreCase(visibility)) {
            return true;
        }

        return userId != null && post.getOwnerId().equals(userId);
    }

    private Post ownedPost(Long id, Long ownerId) {
        return postRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new UnauthorizedException("无权操作该文章"));
    }
}
