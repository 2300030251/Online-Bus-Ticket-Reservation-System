package com.busconnect.user.service;

import com.busconnect.user.dto.UserDtos.*;
import com.busconnect.user.entity.SavedPassenger;
import com.busconnect.user.entity.UserProfile;
import com.busconnect.user.repository.SavedPassengerRepository;
import com.busconnect.user.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserProfileService {

    private final UserProfileRepository profileRepo;
    private final SavedPassengerRepository passengerRepo;

    public UserProfileService(UserProfileRepository profileRepo, SavedPassengerRepository passengerRepo) {
        this.profileRepo = profileRepo;
        this.passengerRepo = passengerRepo;
    }

    @Transactional
    public UserProfile upsertFromAuthEvent(Long authUserId, String fullName, String email, String phone, String role) {
        String normalizedEmail = email.trim().toLowerCase();
        UserProfile profile = profileRepo.findByEmailIgnoreCase(normalizedEmail)
                .orElseGet(UserProfile::new);
        profile.setAuthUserId(authUserId);
        if (profile.getFullName() == null || profile.getFullName().isBlank()) {
            profile.setFullName(fullName != null && !fullName.isBlank() ? fullName : normalizedEmail);
        }
        profile.setEmail(normalizedEmail);
        if (profile.getPhone() == null && phone != null) {
            profile.setPhone(phone);
        }
        profile.setRole(role != null ? role : "PASSENGER");
        return profileRepo.save(profile);
    }

    @Transactional
    public ProfileResponse getOrCreateProfile(String email, Long authUserId, String fullName, String role) {
        UserProfile profile = profileRepo.findByEmailIgnoreCase(email)
                .orElseGet(() -> upsertFromAuthEvent(authUserId, fullName, email, null, role));
        return toResponse(profile);
    }

    @Transactional
    public ProfileResponse updateProfile(String email, UpdateProfileRequest req) {
        UserProfile profile = profileRepo.findByEmailIgnoreCase(email)
                .orElseGet(() -> {
                    UserProfile p = new UserProfile();
                    p.setEmail(email.toLowerCase());
                    p.setRole("PASSENGER");
                    return p;
                });
        profile.setFullName(req.fullName().trim());
        profile.setPhone(req.phone());
        profile.setGender(req.gender());
        profile.setDateOfBirth(req.dateOfBirth());
        profile.setAddress(req.address());
        profile.setCity(req.city());
        profile.setState(req.state());
        return toResponse(profileRepo.save(profile));
    }

    @Transactional(readOnly = true)
    public List<ProfileResponse> listAllProfiles() {
        return profileRepo.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProfileResponse getById(Long id) {
        return toResponse(profileRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User profile not found")));
    }

    @Transactional(readOnly = true)
    public List<SavedPassengerResponse> getSavedPassengers(String email) {
        UserProfile profile = profileRepo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Profile not found"));
        return passengerRepo.findByProfileIdOrderByCreatedAtDesc(profile.getId())
                .stream().map(this::toPassengerResponse).toList();
    }

    @Transactional
    public SavedPassengerResponse addSavedPassenger(String email, SavedPassengerRequest req) {
        UserProfile profile = profileRepo.findByEmailIgnoreCase(email)
                .orElseGet(() -> upsertFromAuthEvent(null, email, email, null, "PASSENGER"));
        SavedPassenger p = new SavedPassenger();
        p.setProfile(profile);
        p.setFullName(req.fullName().trim());
        p.setAge(req.age());
        p.setGender(req.gender().trim().toUpperCase());
        p.setIdProofType(req.idProofType());
        p.setIdProofNumber(req.idProofNumber());
        return toPassengerResponse(passengerRepo.save(p));
    }

    @Transactional
    public void deleteSavedPassenger(String email, Long passengerId) {
        UserProfile profile = profileRepo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Profile not found"));
        SavedPassenger passenger = passengerRepo.findByIdAndProfileId(passengerId, profile.getId())
                .orElseThrow(() -> new IllegalArgumentException("Saved passenger not found"));
        passengerRepo.delete(passenger);
    }

    private ProfileResponse toResponse(UserProfile p) {
        return new ProfileResponse(
                p.getId(), p.getAuthUserId(), p.getFullName(), p.getEmail(), p.getPhone(),
                p.getGender(), p.getDateOfBirth(), p.getAddress(), p.getCity(),
                p.getState(), p.getRole(), p.getCreatedAt(), p.getUpdatedAt()
        );
    }

    private SavedPassengerResponse toPassengerResponse(SavedPassenger p) {
        return new SavedPassengerResponse(
                p.getId(), p.getFullName(), p.getAge(), p.getGender(),
                p.getIdProofType(), p.getIdProofNumber(), p.getCreatedAt()
        );
    }
}
