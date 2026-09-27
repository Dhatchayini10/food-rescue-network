


package com.foodrescue.network.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.foodrescue.network.entity.Ngo;

@Repository
public interface NgoRepository extends JpaRepository<Ngo, Integer> {

    Optional<Ngo> findByUser_UserId(Integer userId);
}