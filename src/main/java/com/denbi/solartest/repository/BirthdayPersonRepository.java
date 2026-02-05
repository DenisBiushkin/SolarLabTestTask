package com.denbi.solartest.repository;


import com.denbi.solartest.entity.BirthdayPersonEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface BirthdayPersonRepository extends
        JpaRepository<BirthdayPersonEntity,Long> {

    @Query("SELECT p FROM BirthdayPersonEntity p WHERE " +
            "EXTRACT(MONTH FROM p.birthDate) = :month AND " +
            "EXTRACT(DAY FROM p.birthDate) = :day")
    List<BirthdayPersonEntity> findByBirthDateMonthAndDay(
            @Param("month") int month,
            @Param("day") int day);

//    @Query("SELECT p FROM BirthdayPersonEntity p WHERE " +
//            "EXTRACT(MONTH FROM p.birthDate) = :currentMonth AND " +
//            "EXTRACT(DAY FROM p.birthDate) >= :currentDay OR " +
//            "EXTRACT(MONTH FROM p.birthDate) = :nextMonth " +
//            "ORDER BY EXTRACT(MONTH FROM p.birthDate), EXTRACT(DAY FROM p.birthDate)")
//    List<BirthdayPersonEntity> findUpcomingBirthdays(
//            @Param("currentMonth") int currentMonth,
//            @Param("currentDay") int currentDay,
//            @Param("nextMonth") int nextMonth);
@Query("SELECT p FROM BirthdayPersonEntity p WHERE " +
        "(" +
        "   (EXTRACT(MONTH FROM p.birthDate) = :currentMonth AND " +
        "    EXTRACT(DAY FROM p.birthDate) > :currentDay) OR " +
        "   (EXTRACT(MONTH FROM p.birthDate) = :nextMonth AND " +
        "    EXTRACT(DAY FROM p.birthDate) <= :daysNextMonth)" +
        ") " +
        "AND (" +
        "   (EXTRACT(MONTH FROM p.birthDate) = :currentMonth AND " +
        "    EXTRACT(DAY FROM p.birthDate) <= :maxDayCurrentMonth) OR " +
        "   (EXTRACT(MONTH FROM p.birthDate) = :nextMonth)" +
        ") " +
        "ORDER BY EXTRACT(MONTH FROM p.birthDate), EXTRACT(DAY FROM p.birthDate)")
List<BirthdayPersonEntity> findUpcomingBirthdays(
        @Param("currentMonth") int currentMonth,
        @Param("currentDay") int currentDay,
        @Param("nextMonth") int nextMonth,
        @Param("maxDayCurrentMonth") int maxDayCurrentMonth,
        @Param("daysNextMonth") int daysNextMonth);

    @Query("SELECT p FROM BirthdayPersonEntity p " +
            "ORDER BY EXTRACT(MONTH FROM p.birthDate), EXTRACT(DAY FROM p.birthDate)")
    List<BirthdayPersonEntity> findAllOrderByBirthDate();

}
