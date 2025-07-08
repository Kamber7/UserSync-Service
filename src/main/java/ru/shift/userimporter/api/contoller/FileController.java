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
    public ResponseEntity<FileIdResponse> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            Long fileId = fileStorageService.uploadFile(file);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(new FileIdResponse(fileId));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    @PostMapping("/{fileId}/processing")
    public ResponseEntity<Void> processFile(@PathVariable Long fileId) {
        try {
            fileProcessingService.processFile(fileId);
            return ResponseEntity
                    .status(HttpStatus.NO_CONTENT)
                    .build();
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .build();
        }
    }

    @GetMapping("/statistics")
    public ResponseEntity<List<FileResponse>> getFilesStatistics(
            @RequestParam(required = false) FileStatus status) {
        try {
            List<FileResponse> statistics = fileStorageService.getFilesByStatus(status)
                    .stream()
                    .map(fileMapper::toFileResponse)
                    .toList();

            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    @GetMapping("/{fileId}/statistics")
    public ResponseEntity<DetailedFileStatistic> getDetailedStatistics(
            @PathVariable Long fileId) {
        try {
            DetailedFileStatistic statistic = fileMapper.toDetailedFileStatistic(
                    fileStorageService.getFileById(fileId),
                    fileProcessingService.getProcessingErrors(fileId)
            );

            return ResponseEntity.ok(statistic);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .build();
        }
    }
}