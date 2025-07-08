package ru.shift.userimporter.core.service;

import org.springframework.web.multipart.MultipartFile;
import ru.shift.userimporter.core.model.FileStatus;
import ru.shift.userimporter.core.model.UploadedFile;

import java.nio.file.Path;
import java.util.List;

public interface FileStorageService {
    Long uploadFile(MultipartFile file);
    UploadedFile getFileById(Long fileId);
    List<UploadedFile> getFilesByStatus(FileStatus status);
}