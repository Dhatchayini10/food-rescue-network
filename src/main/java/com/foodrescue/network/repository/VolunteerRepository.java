package com.foodrescue.network.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.foodrescue.network.entity.Volunteer;

@Repository
public interface VolunteerRepository extends JpaRepository<Volunteer, Integer> {

    Optional<Volunteer> findByUser_UserId(Integer userId);

    List<Volunteer> findByAvailabilityStatus(
            Volunteer.AvailabilityStatus status);
}