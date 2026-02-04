package com.denbi.solartest.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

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

    private Integer age;
    private Integer daysUntilBirthday;
    private boolean isBirthdayToday;
    private boolean isUpcoming;

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public void calculateAgeAndStatus() {
    }
}
