package com.foodrescue.network.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.foodrescue.network.entity.FoodDonation;

@Repository
public interface FoodDonationRepository extends JpaRepository<FoodDonation, Integer> {

    List<FoodDonation> findByStatus(FoodDonation.Status status);

    List<FoodDonation> findByDonor_UserId(Integer userId);
}