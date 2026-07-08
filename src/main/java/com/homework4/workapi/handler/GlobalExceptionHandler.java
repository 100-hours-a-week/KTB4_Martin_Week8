package com.homework4.workapi.handler;


import com.homework4.workapi.dto.CommonResponse;
import com.homework4.workapi.exception.BusinessException;
import com.homework4.workapi.exception.NotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<CommonResponse<Void>> handleNotFound(
            NotFoundException exception) {

        return ResponseEntity
                .status(exception.getStatus())
                .body(CommonResponse.of(exception.getCode(), null));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<CommonResponse<Void>> handleBusiness(
            BusinessException exception) {

        return ResponseEntity
                .status(exception.getStatus())
                .body(CommonResponse.of(exception.getCode(), null));
    }
}