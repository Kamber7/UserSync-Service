package ru.shift.userimporter.api.error;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.shift.userimporter.core.exception.ClashException;
import ru.shift.userimporter.core.model.FileErrorCode;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {

    @ExceptionHandler(ClashException.class)
    public ResponseEntity<ErrorResponse> handleClashException(ClashException ex) {
        HttpStatus status = ex.isFileError()
                ? (ex.getFileErrorCode() == FileErrorCode.FILE_EMPTY
                ? HttpStatus.BAD_REQUEST
                : HttpStatus.CONFLICT)
                : HttpStatus.BAD_REQUEST;

        return ResponseEntity
                .status(status)
                .body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.builder()
                        .message("Internal server error")
                        .build());
    }

    private HttpStatus determineHttpStatus(ClashException ex) {
        if (ex.isFileError()) {
            return switch (ex.getFileErrorCode()) {
                case FILE_EMPTY, DUPLICATE_FILE -> HttpStatus.BAD_REQUEST;
                case FILE_ALREADY_EXIST -> HttpStatus.CONFLICT;
                case NOT_FILE_WITH_ID -> HttpStatus.NOT_FOUND;
                case FILE_STORAGE_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
            };
        }
        return HttpStatus.BAD_REQUEST;
    }
}