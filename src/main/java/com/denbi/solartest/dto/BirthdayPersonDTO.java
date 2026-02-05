package com.denbi.solartest.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BirthdayPersonDTO implements Comparable<BirthdayPersonDTO>  {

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
    private BirthdayStatus status;

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public void calculateAgeAndStatus() {
        LocalDate today = LocalDate.now();
        this.age = calculateAge(birthDate, today);
        LocalDate nextBirthday = getNextBirthday();
        this.daysUntilBirthday = (int) ChronoUnit.DAYS.between(today, nextBirthday);
        this.status = determineBirthdayStatus(today, nextBirthday);
    }

    private Integer calculateAge(LocalDate birthDate, LocalDate today) {
        int age = today.getYear() - birthDate.getYear();

        // Корректируем, если день рождения в этом году еще не наступил
        boolean hasBirthdayPassedThisYear =
                (today.getMonthValue() > birthDate.getMonthValue()) ||
                        (today.getMonthValue() == birthDate.getMonthValue() &&
                                today.getDayOfMonth() >= birthDate.getDayOfMonth());

        if (!hasBirthdayPassedThisYear) {
            age--;
        }

        return age;
    }

    public LocalDate getNextBirthday() {
        LocalDate today = LocalDate.now();
        LocalDate thisYearBirthday = birthDate.withYear(today.getYear());

        if (thisYearBirthday.isBefore(today)) {
            // День рождения в этом году уже прошел, берем следующий год
            return thisYearBirthday.plusYears(1);
        }

        return thisYearBirthday;
    }

    private BirthdayStatus determineBirthdayStatus(LocalDate today, LocalDate nextBirthday) {
        // 1. Проверяем, сегодня ли день рождения
        if (birthDate.getMonth() == today.getMonth() && birthDate.getDayOfMonth() == today.getDayOfMonth()) {
            return BirthdayStatus.TODAY;
        }

        LocalDate thisYearBirthday = birthDate.withYear(today.getYear());

        // прошел ли день рождения в этом году
        if (thisYearBirthday.isBefore(today)) {
            return BirthdayStatus.PAST_THIS_YEAR;
        }

        // будет ли день рождения в течении 30 дней
        if (thisYearBirthday.getYear() == today.getYear() && daysUntilBirthday<31) {
            return BirthdayStatus.UPCOMING;
        }
        return BirthdayStatus.FUTURE;
    }

    @Override
    public int compareTo(BirthdayPersonDTO other) {
        if (this.daysUntilBirthday == null && other.daysUntilBirthday == null) {
            return 0;
        }
        if (this.daysUntilBirthday == null) {
            return 1;
        }
        if (other.daysUntilBirthday == null) {
            return -1;
        }
        return Integer.compare(this.daysUntilBirthday, other.daysUntilBirthday);
    }
}
