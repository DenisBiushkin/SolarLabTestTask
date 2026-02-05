package com.denbi.solartest.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BirthdayPersonRequest {
    @NotBlank(message = "Требуется указать имя")
    @Size(min = 2, max = 70, message = "Имя должно быть длинной от 2 до 70 символов")
    private String firstName;

    @NotBlank(message = "Требуется указать фамилию")
    @Size(min = 2, max = 70, message = "Фамилия должно быть длинной от 2 до 70 символов")
    private String lastName;

    @NotNull(message = "Требуется указать дату рождения")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @PastOrPresent(message = "Дата рождения не может быть в будущем")
    private LocalDate birthDate;

    @Email(message = "Неверный формат Email")
    private String email;

    @Pattern(regexp = "^\\+?[0-9\\s\\-()]{7,}$", message = "Неверный формат номера телефона")
    private String phone;
}
