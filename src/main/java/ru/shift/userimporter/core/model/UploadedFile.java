package ru.shift.userimporter.core.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "uploaded_files")
public class UploadedFile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "inserted_rows")
    private Integer insertedRows;

    @Column(name = "updated_rows")
    private Integer updatedRows;

    @Column(name = "original_filename", length = 50, nullable = false)
    private String originalFilename;

    @Column(name = "storage_path", length = 512, nullable = false)
    private String storagePath;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50, nullable = false)
    private FileStatus fileStatus;

    @Column(name = "hash", length = 40, nullable = false)
    private String hash;

    // Transient-поля для временного хранения данных пользователя из CSV (не сохраняются в БД)
    @Transient
    private String userFirstName;

    @Transient
    private String userLastName;

    @Transient
    private String userMiddleName;

    @Transient
    private String userEmail;

    @Transient
    private String userPhone;

    @Transient
    private LocalDate userBirthDate;

    @Transient
    private OffsetDateTime createdAt;

    @Transient
    private OffsetDateTime updatedAt;
}