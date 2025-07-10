package ru.shift.userimporter.core.util;

import ru.shift.userimporter.core.exception.ClashException;
import ru.shift.userimporter.core.model.ErrorCode;
import ru.shift.userimporter.core.model.UploadedFile;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;

public class CsvParser {
    public static UploadedFile parseLineToUploadedFile(String line) throws ClashException {
        try {
            String[] parts = line.split(",");
            if (parts.length != 6) {
                throw new ClashException(
                        ErrorCode.INVALID_FORMAT,
                        "Некорректное количество полей в строке. Ожидается 6 полей",
                        null
                );
            }

            UploadedFile file = new UploadedFile();
            file.setUserLastName(parts[0].trim());
            file.setUserFirstName(parts[1].trim());
            file.setUserMiddleName(parts[2].trim().isEmpty() ? null : parts[2].trim());
            file.setUserEmail(parts[3].trim());
            file.setUserPhone(parts[4].trim());
            file.setUserBirthDate(LocalDate.parse(parts[5].trim()));
            file.setCreatedAt(OffsetDateTime.now());
            file.setUpdatedAt(OffsetDateTime.now());

            return file;
        } catch (DateTimeParseException e) {
            throw new ClashException(
                    ErrorCode.INVALID_BIRTHDATE,
                    "Некорректный формат даты. Ожидается yyyy-MM-dd",
                    e
            );
        }
    }
}