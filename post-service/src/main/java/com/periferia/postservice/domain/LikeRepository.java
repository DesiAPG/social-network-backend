package com.periferia.postservice.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface LikeRepository extends JpaRepository<Like, LikeId> {

    // Llamado al procedure de Like
    @Modifying
    @Transactional
    @Query(value = "CALL sp_toggle_like(:userId, :postId)", nativeQuery = true)
    void toggleLikeProc(@Param("userId") Long userId, @Param("postId") Long postId);

    @Query("SELECT COUNT(l) FROM Like l WHERE l.postId = :postId")
    long countLikesByPostId(@Param("postId") Long postId);
}