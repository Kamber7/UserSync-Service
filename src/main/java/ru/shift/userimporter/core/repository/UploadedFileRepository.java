package ru.shift.userimporter.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.shift.userimporter.core.model.FileStatus;
import ru.shift.userimporter.core.model.UploadedFile;

import java.util.List;

public interface UploadedFileRepository extends JpaRepository<UploadedFile, Long> {
    List<UploadedFile> findByFileStatus(FileStatus status);

    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM UploadedFile u WHERE u.hash = :hash")
    boolean existsByHash(String hash);
}