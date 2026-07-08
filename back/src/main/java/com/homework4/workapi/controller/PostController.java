package com.homework4.workapi.controller;

import com.homework4.workapi.dto.*;
import com.homework4.workapi.service.PostService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/posts")
public class PostController {
    @Autowired
    private PostService postService;

    @PostMapping
    public CommonResponse<PostResponse> addPost(@AuthenticationPrincipal Long userId, @Valid @RequestBody PostRequest postRequest) {
        PostResponse postResponse = postService.addPost(userId, postRequest);
        if(postResponse == null) {
            return new CommonResponse<>("존재하지 않는 사용자 입니다.", null);
        }
        return new CommonResponse<>("게시글을 등록하였습니다.", postResponse);
    }

    @GetMapping
    public CommonResponse<List<PostResponse>> getPosts() {
        List<PostResponse> posts = postService.getPosts();
        return new CommonResponse<>("게시글 목록을 조회 하였습니다.",  posts);
    }

    @GetMapping("/{postId}")
    public CommonResponse<PostResponse> getPost(
            @PathVariable Long postId,
            @AuthenticationPrincipal Long userId
    ) {

        PostResponse post = postService.getPost(postId, userId);
        return new CommonResponse<>("게시글을 조회 하였습니다.", post);
    }
    @PatchMapping("/{postId}")
    public CommonResponse<PostResponse> updatePost(@Valid @PathVariable Long postId, @AuthenticationPrincipal  Long userId, @Valid @RequestBody UpdatePostRequest postRequest) {
        PostResponse postResponse = postService.updatePost(postId, userId, postRequest);
        return new CommonResponse<>("게시글을 수정하였습니다.", postResponse);
    }

    @DeleteMapping("/{postId}")
    public CommonResponse<PostResponse> deletePost(@PathVariable Long postId, @AuthenticationPrincipal Long userId) {
        PostResponse postResponse = postService.deletePost(postId, userId);
        return new CommonResponse<>("삭제 되었습니다.", postResponse);
    }

    @PostMapping("/{postId}/like")
    public CommonResponse<PostLikeResponse> likePost(@PathVariable Long postId, @AuthenticationPrincipal Long userId) {
        PostLikeResponse response = postService.likePost(postId, userId);
        return new CommonResponse<>("좋아요를 눌렀습니다.", response);
    }

    @PostMapping("/{postId}/unlike")
    public CommonResponse<PostLikeResponse> unlikePost(@PathVariable Long postId, @AuthenticationPrincipal Long userId) {
        PostLikeResponse response = postService.unlikePost(postId, userId);
        return new CommonResponse<>("좋아요를 취소하였습니다.", response);
    }
}
