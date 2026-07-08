package com.homework4.workapi.dtoTest.User;

import com.homework4.workapi.dto.LoginRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginRequestTest {

    private final Validator validator =
            Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    @DisplayName("로그인 요청 success - 올바른 값이면 검증에 성공한다")
    void loginRequest_success() {
        LoginRequest request = createRequest("kim@test.com", "Test1234!");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("로그인 요청 fail - email이 빈칸이면 검증에 실패한다")
    void loginRequest_fail_blankEmail() {
        LoginRequest request = createRequest("", "Test1234!");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);

        assertHasViolation(violations, "email");
    }

    @Test
    @DisplayName("로그인 요청 fail - email 형식이 아니면 검증에 실패한다")
    void loginRequest_fail_invalidEmailFormat() {
        LoginRequest request = createRequest("invalid-email", "Test1234!");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);

        assertHasViolation(violations, "email");
    }

    @Test
    @DisplayName("로그인 요청 fail - password가 빈칸이면 검증에 실패한다")
    void loginRequest_fail_blankPassword() {
        LoginRequest request = createRequest("kim@test.com", "");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);

        assertHasViolation(violations, "password");
    }

    @Test
    @DisplayName("로그인 요청 fail - password가 8자 미만이면 검증에 실패한다")
    void loginRequest_fail_shortPassword() {
        LoginRequest request = createRequest("kim@test.com", "T1!");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);

        assertHasViolation(violations, "password");
    }

    @Test
    @DisplayName("로그인 요청 fail - password가 20자를 초과하면 검증에 실패한다")
    void loginRequest_fail_longPassword() {
        LoginRequest request = createRequest("kim@test.com", "Test1234!Test1234!Test1234!");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);

        assertHasViolation(violations, "password");
    }

    @Test
    @DisplayName("로그인 요청 fail - password에 영문자가 없으면 검증에 실패한다")
    void loginRequest_fail_passwordWithoutLetter() {
        LoginRequest request = createRequest("kim@test.com", "12345678!");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);

        assertHasViolation(violations, "password");
    }

    @Test
    @DisplayName("로그인 요청 fail - password에 숫자가 없으면 검증에 실패한다")
    void loginRequest_fail_passwordWithoutNumber() {
        LoginRequest request = createRequest("kim@test.com", "TestPassword!");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);

        assertHasViolation(violations, "password");
    }

    @Test
    @DisplayName("로그인 요청 fail - password에 특수문자가 없으면 검증에 실패한다")
    void loginRequest_fail_passwordWithoutSpecialCharacter() {
        LoginRequest request = createRequest("kim@test.com", "Test12345");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);

        assertHasViolation(violations, "password");
    }

    private LoginRequest createRequest(String email, String password) {
        LoginRequest request = new LoginRequest();
        ReflectionTestUtils.setField(request, "email", email);
        ReflectionTestUtils.setField(request, "password", password);
        return request;
    }

    private void assertHasViolation(
            Set<ConstraintViolation<LoginRequest>> violations,
            String fieldName
    ) {
        assertTrue(
                violations.stream()
                        .anyMatch(violation ->
                                violation.getPropertyPath().toString().equals(fieldName)
                        )
        );
    }
}