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
    @GetMapping
    public ResponseEntity<ApiResponse<List<BirthdayPersonDTO>>> getAllPersons() {
        List<BirthdayPersonDTO> persons = personService.getAllPersonsBirthday();
        return ResponseEntity.ok(ApiResponse.success(persons));
    }
    @PostMapping
    public ResponseEntity<ApiResponse<BirthdayPersonDTO>> createPerson(
            @Valid @RequestBody BirthdayPersonRequest request) {
        BirthdayPersonDTO person = personService.createPerson(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Person created successfully", person));
    }
}
