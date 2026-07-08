package com.homework4.workapi.controller;

import com.homework4.workapi.dto.*;
import com.homework4.workapi.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/users")
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping("/signup")
    public CommonResponse<UserResponse> signup(@Valid @RequestBody SignupRequest signupRequest) {
        UserResponse userResponse = userService.signup(signupRequest);
        return new CommonResponse<>("회원가입에 성공하였습니다.", userResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<CommonResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest loginRequest,
            HttpServletResponse httpResponse
    ) {
        LoginResult result = userService.login(loginRequest);

        ResponseCookie refreshCookie = ResponseCookie
                .from("refreshToken", result.getRefreshToken())
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(14 * 24 * 60 * 60)
                .sameSite("Strict")
                .build();

        httpResponse.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new CommonResponse<>("로그인에 성공하였습니다.", result.getResponse()));
    }

    @PostMapping("/token/refresh")
    public ResponseEntity<CommonResponse<TokenInfo>> refreshAccessToken(
            @CookieValue(name = "refreshToken", required = false) String refreshToken,
            HttpServletResponse httpResponse
    ) {
        TokenResult result = userService.refreshAccessToken(refreshToken);

        // Refresh Token 회전 시 새 쿠키 세팅
        if (result.getNewRefreshToken() != null) {
            ResponseCookie cookie = ResponseCookie.from("refreshToken", result.getNewRefreshToken())
                    .httpOnly(true)
                    .secure(false)
                    .path("/")
                    .maxAge(14 * 24 * 60 * 60)
                    .sameSite("Lax")
                    .build();
            httpResponse.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        }

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new CommonResponse<>("로그인 성공", result.getToken()));
    }

    @PatchMapping("/me")
    public CommonResponse<UserResponse> updateUser(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody UpdateUserRequest updateUserRequest
    ) {
        UserResponse userResponse = userService.updateUser(userId, updateUserRequest);
        return new CommonResponse<>("회원정보가 수정되었습니다.", userResponse);
    }

    @PatchMapping("/me/password")
    public CommonResponse<UserResponse> updatePassword(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody UpdatePasswordRequest updatePasswordRequest
    ) {
        UserResponse userResponse = userService.updatePassword(userId, updatePasswordRequest);
        return new CommonResponse<>("비밀번호가 수정되었습니다.", userResponse);
    }

    @DeleteMapping("/me")
    public CommonResponse<UserResponse> deleteUser(@AuthenticationPrincipal Long userId) {
        UserResponse userResponse = userService.deleteUser(userId);
        return new CommonResponse<>("회원 탈퇴에 성공하였습니다.", userResponse);
    }
}