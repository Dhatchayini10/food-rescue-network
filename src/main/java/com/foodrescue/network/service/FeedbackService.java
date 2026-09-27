package com.foodrescue.network.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.foodrescue.network.entity.Delivery;
import com.foodrescue.network.entity.Feedback;
import com.foodrescue.network.entity.User;
import com.foodrescue.network.repository.FeedbackRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final DeliveryService deliveryService;

    public Feedback submitFeedback(Integer userId, Integer deliveryId, Integer rating, String comments) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        Delivery delivery = deliveryService.getDeliveryById(deliveryId);
        if (delivery.getStatus() != Delivery.Status.DELIVERED) {
            throw new IllegalStateException("Feedback can only be submitted for a completed delivery");
        }

        User user = new User();
        user.setUserId(userId);

        Feedback feedback = new Feedback();
        feedback.setUser(user);
        feedback.setDelivery(delivery);
        feedback.setRating(rating);
        feedback.setComments(comments);
        return feedbackRepository.save(feedback);
    }

    public List<Feedback> getFeedbackForDelivery(Integer deliveryId) {
        return feedbackRepository.findByDelivery_DeliveryId(deliveryId);
    }
    public List<Feedback> getAllFeedback() {
    return feedbackRepository.findAll();
}
}