package com.foodrescue.network.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.foodrescue.network.entity.Ngo;
import com.foodrescue.network.repository.NgoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NgoService {

    private final NgoRepository ngoRepository;

    public Ngo registerNgo(Ngo ngo) {
           ngo.setVerified(false);
        return ngoRepository.save(ngo);
    }

    public Ngo getNgoById(Integer ngoId) {
        return ngoRepository.findById(ngoId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "NGO not found with id: " + ngoId));
    }

    public Ngo getNgoByUserId(Integer userId) {
        return ngoRepository.findByUser_UserId(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No NGO profile found for user id: " + userId));
    }

    public List<Ngo> getAllNgos() {
        return ngoRepository.findAll();
    }

    public Ngo verifyNgo(Integer ngoId) {
        Ngo ngo = getNgoById(ngoId);
        ngo.setVerified(true);
        return ngoRepository.save(ngo);
    }
}