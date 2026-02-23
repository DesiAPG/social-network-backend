package com.periferia.postservice.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {

    @Modifying
    @Transactional
    @Query(value = "CALL sp_create_post(:userId, :message)", nativeQuery = true)
    void createPostProc(@Param("userId") Long userId, @Param("message") String message);

    @Query(value = """
                SELECT p.id, p.message, p.publication_date as publicationDate, u.alias,
                       (SELECT COUNT(*) FROM likes l WHERE l.post_id = p.id) as likesCount
                FROM posts p
                JOIN users u ON p.user_id = u.id
                WHERE u.alias != :currentAlias
                ORDER BY p.publication_date DESC
            """, nativeQuery = true)
    List<FeedProjection> findFeedExcludingUser(@Param("currentAlias") String currentAlias);

    interface FeedProjection {
        Long getId();

        String getMessage();

        LocalDateTime getPublicationDate();

        String getAlias();

        Long getLikesCount();
    }
}