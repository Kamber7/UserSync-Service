package ru.shift.userimporter.core.service;

import ru.shift.userimporter.api.dto.ProcessingError;

import java.util.List;

public interface FileProcessingService {
    void processFile(Long fileId);
    List<ProcessingError> getProcessingErrors(Long fileId);
}