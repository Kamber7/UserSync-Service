package ru.shift.userimporter.core.util;

import org.springframework.stereotype.Component;
import ru.shift.userimporter.core.exception.ClashException;
import ru.shift.userimporter.core.model.ErrorCode;
import ru.shift.userimporter.core.model.UploadedFile;

import java.time.LocalDate;
import java.time.Period;
import java.util.regex.Pattern;

@Component
public class UserValidator {
    private static final Pattern NAME_PATTERN = Pattern.compile("^[А-ЯЁ][а-яёА-ЯЁ'\\- ]{2,50}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%-]+@(shift\\.com|shift\\.ru)$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^7\\d{10}$");

    public void validate(UploadedFile file) throws ClashException {
        validateName(file.getUserFirstName(), "Имя");
        validateName(file.getUserLastName(), "Фамилия");

        if (file.getUserPhone() == null) {
            throw new ClashException(ErrorCode.INVALID_PHONE, "Phone is required");
        }

        if (file.getUserMiddleName() != null && !file.getUserMiddleName().isEmpty()) {
            validateName(file.getUserMiddleName(), "Отчество");
        }

        validateEmail(file.getUserEmail());
        validatePhone(file.getUserPhone());
        validateBirthDate(file.getUserBirthDate());
    }

    private void validateName(String value, String fieldName) throws ClashException {
        if (value == null || !NAME_PATTERN.matcher(value).matches()) {
            throw new ClashException(
                    getErrorCodeForField(fieldName),
                    String.format("Некорректный формат %s. Должно начинаться с заглавной буквы и содержать только кириллицу", fieldName),
                    null
            );
        }
    }

    private ErrorCode getErrorCodeForField(String fieldName) {
        return switch (fieldName) {
            case "Имя" -> ErrorCode.INVALID_NAME;
            case "Фамилия" -> ErrorCode.INVALID_LAST_NAME;
            case "Отчество" -> ErrorCode.INVALID_MIDDLE_NAME;
            default -> ErrorCode.INVALID_FORMAT;
        };
    }

    private void validateEmail(String email) throws ClashException {
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new ClashException(
                    ErrorCode.INVALID_EMAIL,
                    "Некорректный email. Должен быть в доменах shift.com или shift.ru",
                    null
            );
        }
    }

    private void validatePhone(String phone) throws ClashException {
        if (phone == null || !PHONE_PATTERN.matcher(phone).matches()) {
            throw new ClashException(
                    ErrorCode.INVALID_PHONE,
                    "Некорректный телефон. Должен начинаться с 7 и содержать 11 цифр",
                    null
            );
        }
    }

    private void validateBirthDate(LocalDate birthDate) throws ClashException {
        if (birthDate == null || Period.between(birthDate, LocalDate.now()).getYears() < 18) {
            throw new ClashException(
                    ErrorCode.INVALID_BIRTHDATE,
                    "Дата рождения должна быть указана и пользователь должен быть старше 18 лет",
                    null
            );
        }
    }
}