package com.example.blog.repository;

import com.example.blog.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long> {

    @Query("""
            select p from Post p
            where (p.visibility = 'PUBLIC' or p.visibility is null or p.ownerId is null)
              and (p.deleted = false or p.deleted is null)
            order by p.publishedAt desc, p.id desc
            """)
    List<Post> findPublicVisiblePosts();

    @Query("""
            select p from Post p
            where ((p.ownerId = :userId)
               or (p.visibility = 'PUBLIC')
               or (p.visibility is null)
               or (p.ownerId is null))
              and (p.deleted = false or p.deleted is null)
            order by p.publishedAt desc, p.id desc
            """)
    List<Post> findVisiblePostsForUser(@Param("userId") Long userId);

    List<Post> findAllByOwnerIdAndDeletedTrueOrderByDeletedAtDescIdDesc(Long ownerId);

    Optional<Post> findByIdAndOwnerId(Long id, Long ownerId);
}
