package ru.shift.userimporter.core.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.shift.userimporter.core.exception.ClashException;
import ru.shift.userimporter.core.model.*;
import ru.shift.userimporter.core.repository.UserRepository;
import ru.shift.userimporter.core.util.CsvParser;
import ru.shift.userimporter.core.util.UserValidator;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserLineProcessor {
    private final UserValidator userValidator;
    private final UserRepository userRepository;

    public ProcessLineResult processLine(String line) {
        try {
            // Парсим строку CSV в объект UploadedFile
            UploadedFile fileData = CsvParser.parseLineToUploadedFile(line);

            // Валидируем данные пользователя
            userValidator.validate(fileData); // Изменил метод на validate

            // Ищем существующего пользователя по телефону
            Optional<User> existingUser = userRepository.findByPhone(fileData.getUserPhone());

            // Создаем нового пользователя или используем существующего
            User user = existingUser.orElseGet(User::new);

            // Обновляем данные пользователя
            user.setFirstName(fileData.getUserFirstName());
            user.setLastName(fileData.getUserLastName());
            user.setMiddleName(fileData.getUserMiddleName());
            user.setEmail(fileData.getUserEmail());
            user.setPhone(fileData.getUserPhone());
            user.setBirthDate(fileData.getUserBirthDate());

            // Устанавливаем временные метки
            if (existingUser.isEmpty()) {
                user.setCreatedAt(fileData.getCreatedAt());
            }
            user.setUpdatedAt(fileData.getUpdatedAt());

            // Сохраняем пользователя
            userRepository.save(user);

            return new ProcessLineResult(existingUser.isPresent(), null);
        } catch (ClashException e) {
            return new ProcessLineResult(false, new LineError(line, e));
        }
    }

    public static class ProcessLineResult {
        private final boolean isUpdated;
        private final LineError error;

        public ProcessLineResult(boolean isUpdated, LineError error) {
            this.isUpdated = isUpdated;
            this.error = error;
        }

        public boolean isUpdated() {
            return isUpdated;
        }

        public LineError error() {
            return error;
        }
    }

    public static class LineError {
        private final String rawData;
        private final ClashException exception;

        public LineError(String rawData, ClashException exception) {
            this.rawData = rawData;
            this.exception = exception;
        }

        public String rawData() {
            return rawData;
        }

        public ClashException exception() {
            return exception;
        }
    }
}