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

import com.foodrescue.network.entity.Ngo;
import com.foodrescue.network.service.NgoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/ngos")
@RequiredArgsConstructor
public class NgoController {

    private final NgoService ngoService;

    @PostMapping
    public ResponseEntity<?> registerNgo(@RequestBody Ngo ngo) {
        Ngo saved = ngoService.registerNgo(ngo);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<Ngo>> getAllNgos() {
        return ResponseEntity.ok(ngoService.getAllNgos());
    }

    @GetMapping("/{ngoId}")
    public ResponseEntity<?> getNgo(@PathVariable Integer ngoId) {
        try {
            return ResponseEntity.ok(ngoService.getNgoById(ngoId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getNgoByUserId(@PathVariable Integer userId) {
        try {
            return ResponseEntity.ok(ngoService.getNgoByUserId(userId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{ngoId}/verify")
    public ResponseEntity<?> verifyNgo(@PathVariable Integer ngoId) {
        try {
            return ResponseEntity.ok(ngoService.verifyNgo(ngoId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }
}