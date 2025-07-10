package ru.shift.userimporter.api.error;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.shift.userimporter.core.exception.ClashException;
import ru.shift.userimporter.core.model.ErrorCode;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ClashException.class)
    public ResponseEntity<ErrorResponse> handleFileOperationException(ClashException ex) {
        HttpStatus status;

        if (ex.isFileError()) {
            status = switch (ex.getFileErrorCode()) {
                case FILE_EMPTY, DUPLICATE_FILE -> HttpStatus.BAD_REQUEST;
                case FILE_ALREADY_EXIST -> HttpStatus.CONFLICT;
                case NOT_FILE_WITH_ID -> HttpStatus.NOT_FOUND;
                case FILE_STORAGE_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
            };
        } else {
            status = switch (ex.getErrorCode()) {
                case INVALID_FORMAT, INVALID_NAME, INVALID_LAST_NAME,
                        INVALID_MIDDLE_NAME, INVALID_EMAIL,
                        INVALID_PHONE, INVALID_BIRTHDATE -> HttpStatus.BAD_REQUEST;
            };
        }

        return ResponseEntity
                .status(status)
                .body(ErrorResponse.builder()
                        .message(ex.getMessage())
                        .build());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.builder()
                        .message("Internal server error")
                        .build());
    }
}