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

import com.foodrescue.network.entity.Delivery;
import com.foodrescue.network.service.DeliveryService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/deliveries")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @PostMapping
    public ResponseEntity<?> createDelivery(@RequestBody Map<String, Integer> body) {
        try {
            Delivery delivery = deliveryService.createDelivery(body.get("donationId"), body.get("ngoId"));
            return ResponseEntity.status(HttpStatus.CREATED).body(delivery);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{deliveryId}/assign-volunteer")
    public ResponseEntity<?> assignVolunteer(@PathVariable Integer deliveryId, @RequestBody Map<String, Integer> body) {
        try {
            return ResponseEntity.ok(deliveryService.assignVolunteer(deliveryId, body.get("volunteerId")));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{deliveryId}/start-transit")
    public ResponseEntity<?> startTransit(@PathVariable Integer deliveryId) {
        try {
            return ResponseEntity.ok(deliveryService.startTransit(deliveryId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{deliveryId}/complete")
    public ResponseEntity<?> completeDelivery(@PathVariable Integer deliveryId) {
        try {
            return ResponseEntity.ok(deliveryService.completeDelivery(deliveryId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{deliveryId}/cancel")
    public ResponseEntity<?> cancelDelivery(@PathVariable Integer deliveryId) {
        try {
            return ResponseEntity.ok(deliveryService.cancelDelivery(deliveryId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<?> getDeliveriesByStatus(@PathVariable String status) {
        try {
            Delivery.Status statusEnum = Delivery.Status.valueOf(status.toUpperCase());
            return ResponseEntity.ok(deliveryService.getDeliveriesByStatus(statusEnum));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Invalid status: " + status));
        }
    }
    @GetMapping("/ngo/{ngoId}")
public ResponseEntity<?> getDeliveriesByNgo(@PathVariable Integer ngoId) {
    return ResponseEntity.ok(deliveryService.getDeliveriesByNgo(ngoId));
}
@GetMapping("/volunteer/{volunteerId}")
public ResponseEntity<?> getDeliveriesByVolunteer(@PathVariable Integer volunteerId) {
    return ResponseEntity.ok(deliveryService.getDeliveriesByVolunteer(volunteerId));
}
@GetMapping
public ResponseEntity<List<Delivery>> getAllDeliveries() {
    return ResponseEntity.ok(deliveryService.getAllDeliveries());
}


    @GetMapping("/{deliveryId}")
    public ResponseEntity<?> getDelivery(@PathVariable Integer deliveryId) {
        try {
            return ResponseEntity.ok(deliveryService.getDeliveryById(deliveryId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }
}