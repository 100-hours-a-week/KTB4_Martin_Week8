package com.homework4.workapi.serviceTest.Post;

import com.homework4.workapi.dto.PostRequest;
import com.homework4.workapi.dto.PostResponse;
import com.homework4.workapi.entity.Post;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PostAddServiceTest {

    @Mock
    PostRepository postRepository;

    @Mock
    UserService userService;

    @Mock
    PostLikeRepository postLikeRepository;

    @Mock
    CommentRepository commentRepository;

    @InjectMocks
    PostService postService;

    @Test
    @DisplayName("게시글 생성 success - 게시글을 저장하고 응답을 반환한다.")
    void addPost_success() {
        // given
        Long userId = 1L;

        User user = new User("kim", "kim@test.com", "encodedPassword");
        ReflectionTestUtils.setField(user, "id", userId);

        PostRequest request = new PostRequest();
        ReflectionTestUtils.setField(request, "title", "테스트 제목");
        ReflectionTestUtils.setField(request, "content", "테스트 내용");

        when(userService.findUserById(userId)).thenReturn(user);
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        PostResponse response = postService.addPost(userId, request);

        // then
        assertNotNull(response);
        assertEquals("테스트 제목", response.getTitle());
        assertEquals("테스트 내용", response.getContent());
        assertEquals(userId, response.getUserId());
        assertEquals("kim", response.getUsername());
        assertEquals(0, response.getCommentCount());

        verify(userService, times(1)).findUserById(userId);
        verify(postRepository, times(1)).save(any(Post.class));
    }
}