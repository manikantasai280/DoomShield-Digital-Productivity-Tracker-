package com.MKSprojects.DoomShield.repository;

import com.MKSprojects.DoomShield.entity.Activity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ActivityRepo extends JpaRepository<Activity, Long> {

    // Get today's activities for a specific user
    List<Activity> findByUser_IdAndDate(Long userId, LocalDate date);

    // Optional: get all activities for a user
    List<Activity> findByUser_Id(Long userId);

    // Optional: get activities by date
    List<Activity> findByDate(LocalDate date);
}