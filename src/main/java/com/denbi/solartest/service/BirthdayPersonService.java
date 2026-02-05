package com.denbi.solartest.service;


import com.denbi.solartest.dto.BirthdayPersonDTO;
import com.denbi.solartest.dto.BirthdayPersonRequest;
import com.denbi.solartest.entity.BirthdayPersonEntity;
import com.denbi.solartest.exception.ResourceNotFoundException;
import com.denbi.solartest.repository.BirthdayPersonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class BirthdayPersonService {

    private final BirthdayPersonRepository personRepository;

    private final String NOT_FOUND_BY_ID ="Person not found with id: ";


    public BirthdayPersonDTO createPerson(BirthdayPersonRequest request) {
        BirthdayPersonEntity person = BirthdayPersonEntity.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .birthDate(request.getBirthDate())
                .email(request.getEmail())
                .phoneNumber(request.getPhone())
                .build();

        BirthdayPersonEntity savedPerson = personRepository.save(person);
        return convertToDTO(savedPerson);
    }

    public BirthdayPersonDTO updatePerson(Long id, BirthdayPersonRequest request) {
        BirthdayPersonEntity person = personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND_BY_ID+ id));

        person.setFirstName(request.getFirstName());
        person.setLastName(request.getLastName());
        person.setBirthDate(request.getBirthDate());
        person.setEmail(request.getEmail());
        person.setPhoneNumber(request.getPhone());

        BirthdayPersonEntity updatedPerson = personRepository.save(person);
        return convertToDTO(updatedPerson);
    }
    @Transactional(readOnly = true)
    public List<BirthdayPersonDTO> getUpcomingBirthdays() {
        LocalDate today = LocalDate.now();
        int currentMonth = today.getMonthValue();
        int currentDay = today.getDayOfMonth();
        int nextMonth = today.plusMonths(1).getMonthValue();

        List<BirthdayPersonEntity> persons = personRepository.findUpcomingBirthdays(
                currentMonth, currentDay, nextMonth);

        return persons.stream()
                .limit(10)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    //Сегодняшние
    @Transactional(readOnly = true)
    public List<BirthdayPersonDTO> getTodayBirthdays() {
        LocalDate today = LocalDate.now();
        log.warn(today.toString());
        List<BirthdayPersonEntity> persons = personRepository.findByBirthDateMonthAndDay(
                today.getMonthValue(), today.getDayOfMonth());

        return persons.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BirthdayPersonDTO> getAllPersonsBirthday() {
        return personRepository.findAllOrderByBirthDate().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    private BirthdayPersonDTO convertToDTO(BirthdayPersonEntity person) {
        BirthdayPersonDTO dto = BirthdayPersonDTO.builder()
                .id(person.getId())
                .firstName(person.getFirstName())
                .lastName(person.getLastName())
                .birthDate(person.getBirthDate())
                .email(person.getEmail())
                .phone(person.getPhoneNumber())
                .photoUrl(person.getPhotoPath() != null ?
                        "http://localhost:8081/api/files/" + person.getPhotoPath() : null)
                .build();

        dto.calculateAgeAndStatus();
        return dto;
    }

    public void deletePerson(Long id) {
        if (!personRepository.existsById(id)) {
            throw new ResourceNotFoundException(NOT_FOUND_BY_ID + id);
        }
        personRepository.deleteById(id);

    }

    @Transactional(readOnly = true)
    public BirthdayPersonDTO getPersonById(Long id) {
        BirthdayPersonEntity person = personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND_BY_ID+ id));

        return convertToDTO(person);
    }

    public void updatePersonPhoto(Long id, String photoPath) {
        BirthdayPersonEntity person = personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND_BY_ID+ id));

        person.setPhotoPath(photoPath);
        personRepository.save(person);
    }

}
