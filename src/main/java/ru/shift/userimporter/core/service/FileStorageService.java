package ru.shift.userimporter.core.service;

import org.springframework.web.multipart.MultipartFile;
import ru.shift.userimporter.core.exception.ClashException;
import ru.shift.userimporter.core.model.FileStatus;
import ru.shift.userimporter.core.model.UploadedFile;

import java.util.List;

public interface FileStorageService {
    Long uploadFile(MultipartFile file) throws ClashException;
    UploadedFile getFileById(Long fileId) throws ClashException;
    List<UploadedFile> getFilesByStatus(FileStatus status);
}