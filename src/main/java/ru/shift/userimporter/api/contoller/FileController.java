package ru.shift.userimporter.api.contoller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.shift.userimporter.api.dto.DetailedFileStatistic;
import ru.shift.userimporter.api.dto.FileIdResponse;
import ru.shift.userimporter.api.dto.FileResponse;
import ru.shift.userimporter.api.mapper.FileMapper;
import ru.shift.userimporter.core.exception.ClashException;
import ru.shift.userimporter.core.model.FileErrorCode;
import ru.shift.userimporter.core.model.FileStatus;
import ru.shift.userimporter.core.service.FileProcessingService;
import ru.shift.userimporter.core.service.FileStorageService;

import java.util.List;
@RestController
@RequestMapping("/files")
@RequiredArgsConstructor

public class FileController {
    private final FileStorageService fileStorageService;
    private final FileProcessingService fileProcessingService;
    private final FileMapper fileMapper;

    @PostMapping
    public ResponseEntity<FileIdResponse> uploadFile(@RequestParam("file") MultipartFile file) throws ClashException {
        if (file == null || file.isEmpty()) {
            System.out.println("Обнаружен пустой файл: " +
                    (file == null ? "null" : "size=" + file.getSize()));
            throw new ClashException(FileErrorCode.FILE_EMPTY, "Файл не был предоставлен", null);
        }

        try {
            Long fileId = fileStorageService.uploadFile(file);
            return ResponseEntity.status(HttpStatus.CREATED).body(new FileIdResponse(fileId));
        } catch (ClashException e) {
            System.out.println("Ошибка при загрузке файла: " + e.getMessage());
            throw e;
        }
    }

    @PostMapping("/{fileId}/processing")
    public ResponseEntity<Void> processFile(@PathVariable Long fileId) {
        fileProcessingService.processFile(fileId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/statistics")
    public ResponseEntity<List<FileResponse>> getFilesStatistics(
            @RequestParam(required = false) FileStatus status) {
        List<FileResponse> statistics = fileStorageService.getFilesByStatus(status)
                .stream()
                .map(fileMapper::toFileResponse)
                .toList();
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/{fileId}/statistics")
    public ResponseEntity<DetailedFileStatistic> getDetailedStatistics(
            @PathVariable Long fileId) {
        DetailedFileStatistic statistic = fileMapper.toDetailedFileStatistic(
                fileStorageService.getFileById(fileId),
                fileProcessingService.getProcessingErrors(fileId)
        );
        return ResponseEntity.ok(statistic);
    }
}