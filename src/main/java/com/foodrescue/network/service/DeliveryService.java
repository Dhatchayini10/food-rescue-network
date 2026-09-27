package com.foodrescue.network.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.foodrescue.network.entity.Delivery;
import com.foodrescue.network.entity.FoodDonation;
import com.foodrescue.network.entity.Ngo;
import com.foodrescue.network.entity.Volunteer;
import com.foodrescue.network.repository.DeliveryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final FoodDonationService foodDonationService;
    private final NgoService ngoService;
    private final VolunteerService volunteerService;

    public Delivery createDelivery(Integer donationId, Integer ngoId) {
        FoodDonation donation = foodDonationService.claimDonation(donationId);
        Ngo ngo = ngoService.getNgoById(ngoId);

        Delivery delivery = new Delivery();
        delivery.setDonation(donation);
        delivery.setNgo(ngo);
        delivery.setStatus(Delivery.Status.ASSIGNED);
        return deliveryRepository.save(delivery);
    }

    public Delivery assignVolunteer(Integer deliveryId, Integer volunteerId) {
        Delivery delivery = getDeliveryById(deliveryId);
        Volunteer volunteer = volunteerService.getVolunteerById(volunteerId);

        delivery.setVolunteer(volunteer);
        volunteerService.updateAvailability(volunteerId, Volunteer.AvailabilityStatus.BUSY);
        return deliveryRepository.save(delivery);
    }

    public Delivery startTransit(Integer deliveryId) {
        Delivery delivery = getDeliveryById(deliveryId);
        delivery.setStatus(Delivery.Status.IN_TRANSIT);
        delivery.setPickupTime(LocalDateTime.now());
        return deliveryRepository.save(delivery);
    }

    public Delivery completeDelivery(Integer deliveryId) {
        Delivery delivery = getDeliveryById(deliveryId);
        delivery.setStatus(Delivery.Status.DELIVERED);
        delivery.setDeliveryTime(LocalDateTime.now());

        foodDonationService.markPickedUp(delivery.getDonation().getDonationId());
        if (delivery.getVolunteer() != null) {
            volunteerService.updateAvailability(delivery.getVolunteer().getVolunteerId(), Volunteer.AvailabilityStatus.AVAILABLE);
        }
        return deliveryRepository.save(delivery);
    }

    public Delivery cancelDelivery(Integer deliveryId) {
        Delivery delivery = getDeliveryById(deliveryId);
        delivery.setStatus(Delivery.Status.CANCELLED);
        if (delivery.getVolunteer() != null) {
            volunteerService.updateAvailability(delivery.getVolunteer().getVolunteerId(), Volunteer.AvailabilityStatus.AVAILABLE);
        }
        return deliveryRepository.save(delivery);
    }

    public List<Delivery> getDeliveriesByStatus(Delivery.Status status) {
        return deliveryRepository.findByStatus(status);
    }
    public List<Delivery> getDeliveriesByNgo(Integer ngoId) {
    return deliveryRepository.findByNgo_NgoId(ngoId);
}
public List<Delivery> getDeliveriesByVolunteer(Integer volunteerId) {
    return deliveryRepository.findByVolunteer_VolunteerId(volunteerId);
} public List<Delivery> getAllDeliveries() {
    return deliveryRepository.findAll();
}
    
    public Delivery getDeliveryById(Integer deliveryId) {
        return deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new IllegalArgumentException("Delivery not found with id: " + deliveryId));
    }
}