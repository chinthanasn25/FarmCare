package com.farming.service;

import com.farming.entity.PesticideAdvisory;
import com.farming.entity.UserAccount;

import java.util.List;
import java.util.Optional;

public interface UserService {
    UserAccount registerFarmer(String fullName, String email, String mobileNumber, String rawPassword, String location, String state);
    Optional<UserAccount> findByEmail(String email);
    UserAccount updateProfile(Long userId, String fullName, String mobileNumber, String location, String state);
    boolean toggleSavedAdvisory(Long userId, PesticideAdvisory advisory);
    boolean isAdvisorySaved(Long userId, Long advisoryId);
    List<UserAccount> findAllUsers();
    long countFarmers();
}
