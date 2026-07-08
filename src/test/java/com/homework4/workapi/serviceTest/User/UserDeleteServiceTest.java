package com.homework4.workapi.serviceTest.User;

import com.homework4.workapi.auth.JwtProvider;
import com.homework4.workapi.dto.UserResponse;
import com.homework4.workapi.entity.User;
import com.homework4.workapi.repository.RefreshTokenRepository;
import com.homework4.workapi.repository.UserRepository;
import com.homework4.workapi.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserDeleteServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    RefreshTokenRepository refreshTokenRepository;

    @Mock
    JwtProvider jwtProvider;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    UserService userService;

    @Test
    @DisplayName("회원탈퇴 success - 회원을 삭제하고 삭제된 회원 정보를 반환한다.")
    void deleteUser_success() {
        // given
        User user = new User("kim", "kim@test.com", "encodedPassword");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // when
        UserResponse response = userService.deleteUser(1L);

        // then
        assertEquals("kim", response.getUsername());
        assertEquals("kim@test.com", response.getEmail());

        verify(userRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).delete(user);
    }

    @Test
    @DisplayName("회원탈퇴 fail - 사용자가 없으면 실패한다.")
    void deleteUser_fail_userNotFound() {
        // given
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        // when & then
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.deleteUser(1L)
        );

        assertEquals(404, exception.getStatusCode().value());

        verify(userRepository, times(1)).findById(1L);
        verify(userRepository, never()).delete(any(User.class));
    }
}