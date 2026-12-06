package com.farming.service;

import com.farming.entity.PesticideAdvisory;
import com.farming.entity.Role;
import com.farming.entity.UserAccount;
import com.farming.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserAccountRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserAccountRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserAccount registerFarmer(String fullName, String email, String mobileNumber,
                                      String rawPassword, String location, String state) {
        String normalizedEmail = email.trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        UserAccount user = new UserAccount();
        user.setFullName(fullName.trim());
        user.setEmail(normalizedEmail);
        user.setMobileNumber(mobileNumber.trim());
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setLocation(location != null ? location.trim() : "");
        user.setState(state != null ? state.trim() : "");
        user.setRole(Role.FARMER);
        return userRepository.save(user);
    }

    @Override
    public Optional<UserAccount> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        return userRepository.findByEmailIgnoreCase(email.trim());
    }

    @Override
    @Transactional
    public UserAccount updateProfile(Long userId, String fullName, String mobileNumber, String location, String state) {
        UserAccount user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Farmer account not found."));
        user.setFullName(fullName.trim());
        user.setMobileNumber(mobileNumber.trim());
        user.setLocation(location != null ? location.trim() : "");
        user.setState(state != null ? state.trim() : "");
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public boolean toggleSavedAdvisory(Long userId, PesticideAdvisory advisory) {
        UserAccount user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        boolean exists = user.getSavedAdvisories().stream()
                .anyMatch(item -> item.getId().equals(advisory.getId()));
        if (exists) {
            user.getSavedAdvisories().removeIf(item -> item.getId().equals(advisory.getId()));
            userRepository.save(user);
            return false;
        }
        user.getSavedAdvisories().add(advisory);
        userRepository.save(user);
        return true;
    }

    @Override
    public boolean isAdvisorySaved(Long userId, Long advisoryId) {
        return userRepository.findById(userId)
                .map(user -> user.getSavedAdvisories().stream().anyMatch(a -> a.getId().equals(advisoryId)))
                .orElse(false);
    }

    @Override
    public List<UserAccount> findAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public long countFarmers() {
        return userRepository.countByRole(Role.FARMER);
    }
}
