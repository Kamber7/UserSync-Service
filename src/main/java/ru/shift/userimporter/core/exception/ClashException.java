package ru.shift.userimporter.core.exception;

import lombok.Getter;
import ru.shift.userimporter.core.model.ErrorCode;
import ru.shift.userimporter.core.model.FileErrorCode;

@Getter
public class ClashException extends RuntimeException {
    private ErrorCode errorCode;
    private FileErrorCode fileErrorCode;
    private final Exception originalException;

    public ClashException(ErrorCode errorCode, String message, Exception originalException) {
        super(message);
        this.errorCode = errorCode;
        this.originalException = originalException;
    }

    public ClashException(FileErrorCode fileErrorCode, String message, Exception originalException) {
        super(message);
        this.fileErrorCode = fileErrorCode;
        this.originalException = originalException;
    }


    public ClashException(ErrorCode errorCode, String message) {
        this(errorCode, message, null);
    }


    public boolean isFileError() {
        return fileErrorCode != null;
    }

    public boolean isValidationError() {
        return errorCode != null;
    }

    public String getErrorCodeAsString() {
        return isFileError() ? fileErrorCode.name() : errorCode.name();
    }
}