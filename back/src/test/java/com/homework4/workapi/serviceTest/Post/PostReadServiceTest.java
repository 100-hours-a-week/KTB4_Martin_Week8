package com.homework4.workapi.serviceTest.Post;

import com.homework4.workapi.dto.PostResponse;
import com.homework4.workapi.entity.Post;
import com.homework4.workapi.entity.PostLike;
import com.homework4.workapi.entity.User;
import com.homework4.workapi.repository.CommentRepository;
import com.homework4.workapi.repository.PostLikeRepository;
import com.homework4.workapi.repository.PostRepository;
import com.homework4.workapi.service.PostService;
import com.homework4.workapi.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostReadServiceTest {

    @Mock PostRepository postRepository;
    @Mock UserService userService;
    @Mock PostLikeRepository postLikeRepository;
    @Mock CommentRepository commentRepository;

    @InjectMocks PostService postService;

    @Test
    @DisplayName("게시글 목록 조회 success - 여러 게시글 List 조회")
    void getPosts_success() {
        User user = user(1L, "kim");
        Post post1 = post(10L, user, "제목1", "내용1");
        Post post2 = post(20L, user, "제목2", "내용2");

        when(postRepository.findAllWithUserAndAttaches()).thenReturn(List.of(post1, post2));
        when(commentRepository.countByPost_Id(10L)).thenReturn(2);
        when(commentRepository.countByPost_Id(20L)).thenReturn(0);

        List<PostResponse> responses = postService.getPosts();

        assertEquals(2, responses.size());
        assertEquals("제목1", responses.get(0).getTitle());
        assertEquals(2, responses.get(0).getCommentCount());
        assertFalse(responses.get(0).isLiked());

        verify(postRepository).findAllWithUserAndAttaches();
        verify(commentRepository).countByPost_Id(10L);
        verify(commentRepository).countByPost_Id(20L);
    }

    @Test
    @DisplayName("게시글 단건 조회 success - 좋아요 안 누른 상태")
    void getPost_success_notLiked() {
        Long postId = 10L;
        Long userId = 1L;

        User writer = user(2L, "writer");
        Post post = post(postId, writer, "제목", "내용");

        when(postRepository.findById(postId)).thenReturn(Optional.of(post));
        when(commentRepository.countByPost_Id(postId)).thenReturn(3);
        when(postLikeRepository.findByPost_IdAndUser_Id(postId, userId)).thenReturn(Optional.empty());

        PostResponse response = postService.getPost(postId, userId);

        assertEquals(postId, response.getId());
        assertEquals("제목", response.getTitle());
        assertEquals(3, response.getCommentCount());
        assertFalse(response.isLiked());
    }

    @Test
    @DisplayName("게시글 단건 조회 success - 좋아요 누른 상태")
    void getPost_success_liked() {
        Long postId = 10L;
        Long userId = 1L;

        User user = user(userId, "kim");
        Post post = post(postId, user, "제목", "내용");
        PostLike postLike = new PostLike(post, user);

        when(postRepository.findById(postId)).thenReturn(Optional.of(post));
        when(commentRepository.countByPost_Id(postId)).thenReturn(1);
        when(postLikeRepository.findByPost_IdAndUser_Id(postId, userId)).thenReturn(Optional.of(postLike));

        PostResponse response = postService.getPost(postId, userId);

        assertTrue(response.isLiked());
        assertEquals(1, response.getCommentCount());
    }

    @Test
    @DisplayName("게시글 단건 조회 fail - 게시글이 없으면 실패한다")
    void getPost_fail_notFound() {
        when(postRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> postService.getPost(999L, 1L)
        );

        assertEquals(404, exception.getStatusCode().value());
        verify(commentRepository, never()).countByPost_Id(anyLong());
        verify(postLikeRepository, never()).findByPost_IdAndUser_Id(anyLong(), anyLong());
    }

    private User user(Long id, String username) {
        User user = new User(username, username + "@test.com", "encodedPassword");
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    private Post post(Long id, User user, String title, String content) {
        Post post = new Post(user, title, content);
        ReflectionTestUtils.setField(post, "id", id);
        return post;
    }
}