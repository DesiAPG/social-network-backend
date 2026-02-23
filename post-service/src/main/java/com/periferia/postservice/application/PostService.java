package com.periferia.postservice.application;

import com.periferia.postservice.domain.LikeRepository;
import com.periferia.postservice.domain.PostRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final LikeRepository likeRepository;
    private final SimpMessagingTemplate messagingTemplate; // Para emitir eventos WebSocket

    public PostService(PostRepository postRepository, LikeRepository likeRepository, SimpMessagingTemplate messagingTemplate) {
        this.postRepository = postRepository;
        this.likeRepository = likeRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public void createPost(Long userId, String message) {
        postRepository.createPostProc(userId, message);
    }

    public List<PostRepository.FeedProjection> getFeed(String currentAlias) {
        return postRepository.findFeedExcludingUser(currentAlias);
    }

    public void toggleLike(Long userId, Long postId) {
        likeRepository.toggleLikeProc(userId, postId);

        long newCount = likeRepository.countLikesByPostId(postId);

        messagingTemplate.convertAndSend("/topic/likes", new LikeUpdateEvent(postId, newCount));
    }

    public record LikeUpdateEvent(Long postId, long newCount) {
    }
}