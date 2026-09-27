package com.foodrescue.network.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.foodrescue.network.entity.Delivery;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Integer> {

    List<Delivery> findByStatus(Delivery.Status status);

    List<Delivery> findByVolunteer_VolunteerId(Integer volunteerId);
    List<Delivery> findByNgo_NgoId(Integer ngoId);
    
}