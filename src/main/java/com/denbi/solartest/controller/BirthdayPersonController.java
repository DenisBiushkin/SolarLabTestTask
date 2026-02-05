package com.denbi.solartest.controller;


import com.denbi.solartest.dto.ApiResponse;
import com.denbi.solartest.dto.BirthdayPersonDTO;
import com.denbi.solartest.dto.BirthdayPersonRequest;
import com.denbi.solartest.service.BirthdayPersonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/birthday")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class BirthdayPersonController {

    private final BirthdayPersonService personService;

    // 1. Получение всех
    @GetMapping
    public ResponseEntity<ApiResponse<List<BirthdayPersonDTO>>> getAllPersons() {
        List<BirthdayPersonDTO> persons = personService.getAllPersonsBirthday();
        return ResponseEntity.ok(ApiResponse.success(persons));
    }

    //2.1 Сегодняшние ДР
    @GetMapping("/today")
    public ResponseEntity<ApiResponse<List<BirthdayPersonDTO>>> getTodayBirthdays() {
        List<BirthdayPersonDTO> persons = personService.getTodayBirthdays();
        return ResponseEntity.ok(ApiResponse.success(persons));
    }

    //2.2 Ближайшие ДР
    @GetMapping("/upcoming")
    public ResponseEntity<ApiResponse<List<BirthdayPersonDTO>>> getUpcomingBirthdays() {
        List<BirthdayPersonDTO> persons = personService.getUpcomingBirthdays();
        return ResponseEntity.ok(ApiResponse.success(persons));
    }

    //3. Добавление в список ДР
    @PostMapping
    public ResponseEntity<ApiResponse<BirthdayPersonDTO>> createPerson(
            @Valid @RequestBody BirthdayPersonRequest request) {
        BirthdayPersonDTO person = personService.createPerson(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Person created successfully", person));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BirthdayPersonDTO>> updatePerson(
            @PathVariable Long id,
            @Valid @RequestBody BirthdayPersonRequest request) {
        BirthdayPersonDTO person = personService.updatePerson(id, request);
        return ResponseEntity.ok(ApiResponse.success("Person updated successfully", person));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePerson(@PathVariable Long id) {
        personService.deletePerson(id);
        return ResponseEntity.ok(ApiResponse.success("BirthdayPerson deleted successfully", null));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BirthdayPersonDTO>> getPersonById(@PathVariable Long id) {
        BirthdayPersonDTO person = personService.getPersonById(id);
        return ResponseEntity.ok(ApiResponse.success(person));
    }

}
