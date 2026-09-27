package com.foodrescue.network.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodrescue.network.entity.Ngo;
import com.foodrescue.network.entity.User;
import com.foodrescue.network.entity.Volunteer;
import com.foodrescue.network.repository.NgoRepository;
import com.foodrescue.network.repository.UserRepository;
import com.foodrescue.network.repository.VolunteerRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final NgoRepository ngoRepository;
    private final VolunteerRepository volunteerRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User registerUser(User user) {

        // Check duplicate email
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new IllegalArgumentException(
                    "Email already registered: " + user.getEmail());
        }

        // Encrypt password
        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        // Save user first
        User savedUser = userRepository.save(user);

        // Automatically create NGO profile
        if (savedUser.getRole() == User.Role.NGO) {

            Ngo ngo = new Ngo();

            ngo.setUser(savedUser);

            // Since registration page currently does not ask
            // for organization name, use the user's name.
            ngo.setOrganizationName(
                    savedUser.getName() + " NGO"
            );

            ngo.setContactNumber(
                    savedUser.getPhone()
            );

            ngo.setVerified(false);

            ngoRepository.save(ngo);
        }

        // Automatically create Volunteer profile
        else if (savedUser.getRole() == User.Role.VOLUNTEER) {

            Volunteer volunteer = new Volunteer();

            volunteer.setUser(savedUser);

            volunteer.setVehicleType("Not specified");

            volunteer.setAvailabilityStatus(
                    Volunteer.AvailabilityStatus.AVAILABLE
            );

            volunteer.setAreaCovered("Not specified");

            volunteerRepository.save(volunteer);
        }

        return savedUser;
    }

    public Optional<User> login(String email, String rawPassword) {

        Optional<User> userOpt =
                userRepository.findByEmail(email);

        if (userOpt.isPresent()
                && passwordEncoder.matches(
                        rawPassword,
                        userOpt.get().getPassword())) {

            return userOpt;
        }

        return Optional.empty();
    }

    public User getUserById(Integer userId) {

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found with id: "
                                        + userId));
    }

    // Get all users for Admin Dashboard
    public List<User> getAllUsers() {

        return userRepository.findAll();
    }
}