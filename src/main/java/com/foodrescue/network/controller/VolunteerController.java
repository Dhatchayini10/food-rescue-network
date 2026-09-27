package com.foodrescue.network.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.foodrescue.network.entity.Volunteer;
import com.foodrescue.network.service.VolunteerService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/volunteers")
@RequiredArgsConstructor
public class VolunteerController {

    private final VolunteerService volunteerService;

    @PostMapping
    public ResponseEntity<?> registerVolunteer(@RequestBody Volunteer volunteer) {
        Volunteer saved = volunteerService.registerVolunteer(volunteer);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/available")
    public ResponseEntity<List<Volunteer>> getAvailableVolunteers() {
        return ResponseEntity.ok(volunteerService.getAvailableVolunteers());
    }

    @GetMapping("/{volunteerId}")
    public ResponseEntity<?> getVolunteer(@PathVariable Integer volunteerId) {
        try {
            return ResponseEntity.ok(volunteerService.getVolunteerById(volunteerId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getVolunteerByUserId(@PathVariable Integer userId) {
        try {
            return ResponseEntity.ok(volunteerService.getVolunteerByUserId(userId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{volunteerId}/availability")
    public ResponseEntity<?> updateAvailability(@PathVariable Integer volunteerId, @RequestBody Map<String, String> body) {
        try {
            Volunteer.AvailabilityStatus status = Volunteer.AvailabilityStatus.valueOf(body.get("status"));
            return ResponseEntity.ok(volunteerService.updateAvailability(volunteerId, status));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Invalid status or volunteer id: " + e.getMessage()));
        }
    }
}
