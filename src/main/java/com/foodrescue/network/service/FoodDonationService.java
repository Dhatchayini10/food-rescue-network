package com.foodrescue.network.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.foodrescue.network.entity.FoodDonation;
import com.foodrescue.network.entity.User;
import com.foodrescue.network.repository.FoodDonationRepository;
import com.foodrescue.network.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FoodDonationService {

    private final FoodDonationRepository foodDonationRepository;
    private final UserRepository userRepository;

    // CREATE DONATION
    public FoodDonation createDonation(FoodDonation donation) {

        // Get donor ID from request
        Integer donorId = donation.getDonor().getUserId();

        // Load complete user from database
        User donor = userRepository.findById(donorId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Donor not found with id: " + donorId));

        // Attach complete donor
        donation.setDonor(donor);

        // Default status
        donation.setStatus(FoodDonation.Status.AVAILABLE);

        return foodDonationRepository.save(donation);
    }

    // GET ALL DONATIONS
    public List<FoodDonation> getAllDonations() {
        return foodDonationRepository.findAll();
    }

    // GET AVAILABLE DONATIONS
    public List<FoodDonation> getAvailableDonations() {
        return foodDonationRepository.findByStatus(
                FoodDonation.Status.AVAILABLE);
    }

    // GET DONATIONS BY DONOR
    public List<FoodDonation> getDonationsByDonor(Integer userId) {
        return foodDonationRepository.findByDonor_UserId(userId);
    }

    // CLAIM DONATION
    public FoodDonation claimDonation(Integer donationId) {

        FoodDonation donation = getDonationById(donationId);

        if (donation.getStatus() != FoodDonation.Status.AVAILABLE) {
            throw new IllegalStateException(
                    "Donation is not available to claim. Current status: "
                            + donation.getStatus());
        }

        donation.setStatus(FoodDonation.Status.CLAIMED);

        return foodDonationRepository.save(donation);
    }

    // MARK AS PICKED UP
    public FoodDonation markPickedUp(Integer donationId) {

        FoodDonation donation = getDonationById(donationId);

        if (donation.getStatus() != FoodDonation.Status.CLAIMED) {
            throw new IllegalStateException(
                    "Donation must be CLAIMED before it can be picked up. Current status: "
                            + donation.getStatus());
        }

        donation.setStatus(FoodDonation.Status.PICKED_UP);

        return foodDonationRepository.save(donation);
    }

    // GET DONATION BY ID
    public FoodDonation getDonationById(Integer donationId) {

        return foodDonationRepository.findById(donationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Donation not found with id: " + donationId));
    }
}