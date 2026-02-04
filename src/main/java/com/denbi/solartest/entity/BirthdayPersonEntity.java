package com.denbi.solartest.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;


@Builder
@NoArgsConstructor
@Data
@Entity
@Table(schema = "solarlab", name = "birthday_person")
public class BirthdayPersonEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,name = "first_name")
    private String firstName;

    @Column(nullable = false,name = "second_name")
    private String lastName;

    @Column(nullable = false,name = "birthdate")
    private LocalDate birthDate;

    @Column(name = "phone")
    private String phoneNumber;

    private String email;

    @Column(name = "photo_path")
    private String photoPath;

    @Column(nullable = false,name = "created_at")
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false,name = "updated_at")
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public BirthdayPersonEntity(Long id, String firstName, String lastName, LocalDate birthDate, String phoneNumber, String email, String photoPath, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.photoPath = photoPath;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
