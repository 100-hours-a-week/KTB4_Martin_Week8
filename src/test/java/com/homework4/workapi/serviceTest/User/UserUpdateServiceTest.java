package com.homework4.workapi.serviceTest.User;

import com.homework4.workapi.auth.JwtProvider;
import com.homework4.workapi.dto.UpdatePasswordRequest;
import com.homework4.workapi.dto.UpdateUserRequest;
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
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserUpdateServiceTest {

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
    @DisplayName("회원정보 수정 success - 닉네임 수정에 성공한다.")
    void updateUser_success() {
        // given
        UpdateUserRequest request = new UpdateUserRequest();
        ReflectionTestUtils.setField(request, "username", "newKim");

        User user = new User("kim", "kim@test.com", "encodedPassword");

        when(userRepository.existsByUsername("newKim")).thenReturn(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // when
        UserResponse response = userService.updateUser(1L, request);

        // then
        assertEquals("newKim", response.getUsername());
        assertEquals("kim@test.com", response.getEmail());

        verify(userRepository, times(1)).existsByUsername("newKim");
        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("회원정보 수정 fail - 중복 닉네임이면 실패한다.")
    void updateUser_fail_duplicateUsername() {
        // given
        UpdateUserRequest request = new UpdateUserRequest();
        ReflectionTestUtils.setField(request, "username", "newKim");

        when(userRepository.existsByUsername("newKim")).thenReturn(true);

        // when & then
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.updateUser(1L, request)
        );

        assertEquals(409, exception.getStatusCode().value());

        verify(userRepository, times(1)).existsByUsername("newKim");
        verify(userRepository, never()).findById(anyLong());
    }

    @Test
    @DisplayName("회원정보 수정 fail - 사용자가 없으면 실패한다.")
    void updateUser_fail_userNotFound() {
        // given
        UpdateUserRequest request = new UpdateUserRequest();
        ReflectionTestUtils.setField(request, "username", "newKim");

        when(userRepository.existsByUsername("newKim")).thenReturn(false);
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        // when & then
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.updateUser(1L, request)
        );

        assertEquals(404, exception.getStatusCode().value());

        verify(userRepository, times(1)).existsByUsername("newKim");
        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("비밀번호 수정 success - 새 비밀번호를 암호화해서 저장한다.")
    void updatePassword_success() {
        // given
        UpdatePasswordRequest request = new UpdatePasswordRequest();
        ReflectionTestUtils.setField(request, "newPassword", "New1234!");

        User user = new User("kim", "kim@test.com", "oldEncodedPassword");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("New1234!")).thenReturn("newEncodedPassword");

        // when
        UserResponse response = userService.updatePassword(1L, request);

        // then
        assertEquals("kim", response.getUsername());
        assertEquals("kim@test.com", response.getEmail());
        assertEquals("newEncodedPassword", user.getPassword());

        verify(userRepository, times(1)).findById(1L);
        verify(passwordEncoder, times(1)).encode("New1234!");
    }

    @Test
    @DisplayName("비밀번호 수정 fail - 사용자가 없으면 실패한다.")
    void updatePassword_fail_userNotFound() {
        // given
        UpdatePasswordRequest request = new UpdatePasswordRequest();
        ReflectionTestUtils.setField(request, "newPassword", "New1234!");

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        // when & then
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.updatePassword(1L, request)
        );

        assertEquals(404, exception.getStatusCode().value());

        verify(userRepository, times(1)).findById(1L);
        verify(passwordEncoder, never()).encode(anyString());
    }
}