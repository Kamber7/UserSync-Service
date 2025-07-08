package ru.shift.userimporter.core.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.shift.userimporter.core.model.FileErrorCode;

@Getter
@RequiredArgsConstructor
public class ClashException extends RuntimeException {
    private final FileErrorCode errorCode;
    private final Exception originalException;

    public ClashException(FileErrorCode errorCode, String message, Exception originalException) {
        super(message);
        this.errorCode = errorCode;
        this.originalException = originalException;
    }
}
