package com.example.librarymanagement.handler;

import com.example.librarymanagement.exceptions.BookNotExist;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

@ExceptionHandler(BookNotExist.class)
public ResponseEntity<ErrorResponse> handleOldBook(BookNotExist ex){
    return ResponseEntity
            .status(HttpStatus.FORBIDDEN)
            .body((ErrorResponse) new com.example.librarymanagement.Model.ErrorResponse(404,ex.getMessage()));

    }
}
