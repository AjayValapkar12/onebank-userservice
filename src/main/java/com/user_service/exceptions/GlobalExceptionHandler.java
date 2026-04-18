package com.user_service.exceptions;

import com.user_service.exceptions.customs.AccountLocked;
import com.user_service.exceptions.customs.InvalidCredential;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler(InvalidCredential.class)
    public ResponseEntity<?> handleInvalidCredential(InvalidCredential ex){
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "error", "Invalid Credential",
                        "message", ex.getMessage()
                ));
    }

    @ExceptionHandler(AccountLocked.class)
    public ResponseEntity<?> handleLockedAccount(AccountLocked ex){
        return ResponseEntity
                .status(HttpStatus.LOCKED)
                .body(Map.of(
                        "error", "Account Locked",
                        "message", ex.getMessage()
                ));
    }

}
