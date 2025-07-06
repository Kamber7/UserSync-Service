package ru.shift.userimporter.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.shift.userimporter.core.model.ProcessingError;
import java.util.List;

public interface FileProcessingErrorRepository extends JpaRepository<ProcessingError, Long> {
    List<ProcessingError> findByFileId(Long fileId);
}