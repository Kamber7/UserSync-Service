package ru.shift.userimporter.core.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.shift.userimporter.core.exception.ClashException;
import ru.shift.userimporter.core.model.FileErrorCode;
import ru.shift.userimporter.core.model.FileStatus;
import ru.shift.userimporter.core.model.UploadedFile;
import ru.shift.userimporter.core.repository.UploadedFileRepository;
import ru.shift.userimporter.core.service.FileStorageService;
import ru.shift.userimporter.core.util.FileUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileStorageServiceImpl implements FileStorageService {
    private final UploadedFileRepository uploadedFileRepository;
    private final Path storageLocation = Paths.get("./uploads");

    @Override
    @Transactional
    public Long uploadFile(MultipartFile file) throws ClashException {
        if (file == null || file.isEmpty()) {
            throw new ClashException(FileErrorCode.FILE_EMPTY, "File is empty", null);
        }

        try {
            String originalFilename = file.getOriginalFilename();
            String fileHash = FileUtils.calculateFileHash(file.getBytes());

            if (uploadedFileRepository.existsByHash(fileHash)) {
                throw new ClashException(FileErrorCode.DUPLICATE_FILE,
                        "File already exists", null);
            }

            if (!Files.exists(storageLocation)) {
                Files.createDirectories(storageLocation);
            }

            String storageFilename = UUID.randomUUID() + "_" + originalFilename;
            Path filePath = storageLocation.resolve(storageFilename);
            Files.copy(file.getInputStream(), filePath);

            UploadedFile uploadedFile = new UploadedFile();
            uploadedFile.setOriginalFilename(originalFilename);
            uploadedFile.setStoragePath(filePath.toString());
            uploadedFile.setFileStatus(FileStatus.NEW);
            uploadedFile.setHash(fileHash);
            uploadedFile.setInsertedRows(0);
            uploadedFile.setUpdatedRows(0);

            return uploadedFileRepository.save(uploadedFile).getId();
        } catch (IOException e) {
            throw new ClashException(FileErrorCode.FILE_STORAGE_ERROR,
                    "Failed to store file", e);
        }
    }

    // Остальные методы без изменений
    @Override
    public UploadedFile getFileById(Long fileId) throws ClashException {
        return uploadedFileRepository.findById(fileId)
                .orElseThrow(() -> new ClashException(FileErrorCode.NOT_FILE_WITH_ID,
                        "File not found with id: " + fileId, null));
    }

    @Override
    public List<UploadedFile> getFilesByStatus(FileStatus status) {
        if (status == null) {
            return uploadedFileRepository.findAll();
        }
        return uploadedFileRepository.findByFileStatus(status);
    }
}