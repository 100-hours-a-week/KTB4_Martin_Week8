package com.homework4.workapi.dtoTest.Post;

import com.homework4.workapi.dto.PostRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PostRequestTest {

    private final Validator validator =
            Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    @DisplayName("게시글 생성 요청 success - 올바른 값이면 검증에 성공한다")
    void postRequest_success() {
        PostRequest request = createRequest("게시글 제목", "게시글 내용");

        Set<ConstraintViolation<PostRequest>> violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("게시글 생성 요청 fail - title이 빈칸이면 검증에 실패한다")
    void postRequest_fail_blankTitle() {
        PostRequest request = createRequest("", "게시글 내용");

        Set<ConstraintViolation<PostRequest>> violations = validator.validate(request);

        assertHasViolation(violations, "title");
    }

    @Test
    @DisplayName("게시글 생성 요청 fail - content가 빈칸이면 검증에 실패한다")
    void postRequest_fail_blankContent() {
        PostRequest request = createRequest("게시글 제목", "");

        Set<ConstraintViolation<PostRequest>> violations = validator.validate(request);

        assertHasViolation(violations, "content");
    }

    private PostRequest createRequest(String title, String content) {
        PostRequest request = new PostRequest();
        ReflectionTestUtils.setField(request, "title", title);
        ReflectionTestUtils.setField(request, "content", content);
        return request;
    }

    private void assertHasViolation(
            Set<ConstraintViolation<PostRequest>> violations,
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