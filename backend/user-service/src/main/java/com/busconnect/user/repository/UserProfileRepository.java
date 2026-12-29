package com.busconnect.user.repository;

import com.busconnect.user.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    Optional<UserProfile> findByEmailIgnoreCase(String email);
    Optional<UserProfile> findByAuthUserId(Long authUserId);
}
