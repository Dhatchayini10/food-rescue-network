package com.foodrescue.network.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.foodrescue.network.entity.Feedback;
import com.foodrescue.network.service.FeedbackService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    @PostMapping
    public ResponseEntity<?> submitFeedback(@RequestBody Map<String, Object> body) {
        try {
            Integer userId = (Integer) body.get("userId");
            Integer deliveryId = (Integer) body.get("deliveryId");
            Integer rating = (Integer) body.get("rating");
            String comments = (String) body.get("comments");

            Feedback feedback = feedbackService.submitFeedback(userId, deliveryId, rating, comments);
            return ResponseEntity.status(HttpStatus.CREATED).body(feedback);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }
    @GetMapping
public ResponseEntity<List<Feedback>> getAllFeedback() {
    return ResponseEntity.ok(feedbackService.getAllFeedback());
}

    @GetMapping("/delivery/{deliveryId}")
    public ResponseEntity<List<Feedback>> getFeedbackForDelivery(@PathVariable Integer deliveryId) {
        return ResponseEntity.ok(feedbackService.getFeedbackForDelivery(deliveryId));
    }
}