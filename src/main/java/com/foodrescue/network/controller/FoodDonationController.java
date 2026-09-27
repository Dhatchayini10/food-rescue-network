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

import com.foodrescue.network.entity.FoodDonation;
import com.foodrescue.network.service.FoodDonationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/donations")
@RequiredArgsConstructor
public class FoodDonationController {

    private final FoodDonationService foodDonationService;

    // ==========================================
    // CREATE DONATION
    // POST /api/donations
    // ==========================================
    @PostMapping
    public ResponseEntity<?> createDonation(
            @RequestBody FoodDonation donation) {

        FoodDonation saved =
                foodDonationService.createDonation(donation);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(saved);
    }

    // ==========================================
    // GET ALL DONATIONS - ADMIN
    // GET /api/donations
    // ==========================================
    @GetMapping
    public ResponseEntity<List<FoodDonation>> getAllDonations() {

        return ResponseEntity.ok(
                foodDonationService.getAllDonations()
        );
    }

    // ==========================================
    // GET AVAILABLE DONATIONS
    // GET /api/donations/available
    // ==========================================
    @GetMapping("/available")
    public ResponseEntity<List<FoodDonation>> getAvailableDonations() {

        return ResponseEntity.ok(
                foodDonationService.getAvailableDonations()
        );
    }

    // ==========================================
    // GET DONATIONS BY DONOR
    // GET /api/donations/donor/{userId}
    // ==========================================
    @GetMapping("/donor/{userId}")
    public ResponseEntity<List<FoodDonation>> getDonationsByDonor(
            @PathVariable Integer userId) {

        return ResponseEntity.ok(
                foodDonationService.getDonationsByDonor(userId)
        );
    }

    // ==========================================
    // GET DONATION BY ID
    // GET /api/donations/{donationId}
    // ==========================================
    @GetMapping("/{donationId}")
    public ResponseEntity<?> getDonation(
            @PathVariable Integer donationId) {

        try {

            return ResponseEntity.ok(
                    foodDonationService.getDonationById(donationId)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // ==========================================
    // CLAIM DONATION
    // PUT /api/donations/{donationId}/claim
    // ==========================================
    @PutMapping("/{donationId}/claim")
    public ResponseEntity<?> claimDonation(
            @PathVariable Integer donationId) {

        try {

            return ResponseEntity.ok(
                    foodDonationService.claimDonation(donationId)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));

        } catch (IllegalStateException e) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // ==========================================
    // MARK DONATION AS PICKED UP
    // PUT /api/donations/{donationId}/pickup
    // ==========================================
    @PutMapping("/{donationId}/pickup")
    public ResponseEntity<?> markPickedUp(
            @PathVariable Integer donationId) {

        try {

            return ResponseEntity.ok(
                    foodDonationService.markPickedUp(donationId)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));

        } catch (IllegalStateException e) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        }
        
    }
}