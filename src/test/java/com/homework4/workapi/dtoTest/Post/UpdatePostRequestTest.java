package com.homework4.workapi.dtoTest.Post;

import com.homework4.workapi.dto.UpdatePostRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class UpdatePostRequestTest {

    private final Validator validator =
            Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    @DisplayName("게시글 수정 요청 success - 올바른 값이면 검증에 성공한다")
    void updatePostRequest_success() {
        UpdatePostRequest request = createRequest("수정 제목", "수정 내용");

        Set<ConstraintViolation<UpdatePostRequest>> violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("게시글 수정 요청 fail - title이 빈칸이면 검증에 실패한다")
    void updatePostRequest_fail_blankTitle() {
        UpdatePostRequest request = createRequest("", "수정 내용");

        Set<ConstraintViolation<UpdatePostRequest>> violations = validator.validate(request);

        assertHasViolation(violations, "title");
    }

    @Test
    @DisplayName("게시글 수정 요청 fail - content가 빈칸이면 검증에 실패한다")
    void updatePostRequest_fail_blankContent() {
        UpdatePostRequest request = createRequest("수정 제목", "");

        Set<ConstraintViolation<UpdatePostRequest>> violations = validator.validate(request);

        assertHasViolation(violations, "content");
    }

    private UpdatePostRequest createRequest(String title, String content) {
        UpdatePostRequest request = new UpdatePostRequest();
        ReflectionTestUtils.setField(request, "title", title);
        ReflectionTestUtils.setField(request, "content", content);
        return request;
    }

    private void assertHasViolation(
            Set<ConstraintViolation<UpdatePostRequest>> violations,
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