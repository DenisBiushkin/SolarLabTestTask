package com.denbi.solartest.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.Period;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BirthdayPersonDTO {

    private Long id;
    private String firstName;
    private String lastName;
    private String fullName;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;

    private String email;
    private String phone;
    private String photoUrl;


    //переписать на enum
    private Integer age;
    private Integer daysUntilBirthday;
    private boolean isBirthdayToday;
    private boolean isUpcoming;

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public void calculateAgeAndStatus() {
        //Вычисляем флаги для сортировки на фронте
        LocalDate today = LocalDate.now();

        // Возраст
        this.age = Period.between(birthDate, today).getYears();

        //1990-03-31 --> 2026-03-31
        LocalDate nextBirthday = birthDate.withYear(today.getYear());


        //Отредактировать
        if (nextBirthday.isBefore(today) || nextBirthday.isEqual(today)) {
            nextBirthday = nextBirthday.plusYears(1);
        }

        this.daysUntilBirthday = Period.between(today, nextBirthday).getDays();

        this.isBirthdayToday = daysUntilBirthday == 0 &&
                birthDate.getMonth() == today.getMonth() &&
                birthDate.getDayOfMonth() == today.getDayOfMonth();

        this.isUpcoming = daysUntilBirthday <= 30 && daysUntilBirthday > 0;
    }
}
