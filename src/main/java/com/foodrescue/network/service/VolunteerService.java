package com.foodrescue.network.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.foodrescue.network.entity.Volunteer;
import com.foodrescue.network.repository.VolunteerRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VolunteerService {

    private final VolunteerRepository volunteerRepository;

    public Volunteer registerVolunteer(Volunteer volunteer) {
           volunteer.setAvailabilityStatus(Volunteer.AvailabilityStatus.AVAILABLE);
        return volunteerRepository.save(volunteer);
    }

    public Volunteer getVolunteerById(Integer volunteerId) {
        return volunteerRepository.findById(volunteerId)
                .orElseThrow(() -> new IllegalArgumentException("Volunteer not found with id: " + volunteerId));
    }

    public Volunteer getVolunteerByUserId(Integer userId) {
        return volunteerRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("No volunteer profile found for user id: " + userId));
    }

    public List<Volunteer> getAvailableVolunteers() {
        return volunteerRepository.findByAvailabilityStatus(Volunteer.AvailabilityStatus.AVAILABLE);
    }

    public Volunteer updateAvailability(Integer volunteerId, Volunteer.AvailabilityStatus status) {
        Volunteer volunteer = getVolunteerById(volunteerId);
        volunteer.setAvailabilityStatus(status);
        return volunteerRepository.save(volunteer);
    }
}