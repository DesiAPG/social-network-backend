package com.periferia.postservice.infrastructure.web;

import com.periferia.postservice.application.PostService;
import com.periferia.postservice.domain.PostRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/v1/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    // Listar publicaciones de otros usuarios
    @GetMapping("/feed")
    public ResponseEntity<List<PostRepository.FeedProjection>> getFeed(Principal principal) {
        return ResponseEntity.ok(postService.getFeed(principal.getName()));
    }

    // Crear publicación
    @PostMapping
    public ResponseEntity<Void> createPost(Principal principal, @RequestBody CreatePostRequest request) {
        postService.createPost(request.userId(), request.message());
        return ResponseEntity.ok().build();
    }

    // Dar like
    @PostMapping("/{postId}/like")
    public ResponseEntity<Void> toggleLike(@PathVariable Long postId, @RequestBody LikeRequest request) {
        postService.toggleLike(request.userId(), postId);
        return ResponseEntity.ok().build();
    }

    public record CreatePostRequest(Long userId, String message) {
    }

    public record LikeRequest(Long userId) {
    }
}