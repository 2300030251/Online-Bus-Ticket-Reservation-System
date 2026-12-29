package com.busconnect.user.repository;

import com.busconnect.user.entity.SavedPassenger;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SavedPassengerRepository extends JpaRepository<SavedPassenger, Long> {
    List<SavedPassenger> findByProfileIdOrderByCreatedAtDesc(Long profileId);
    Optional<SavedPassenger> findByIdAndProfileId(Long id, Long profileId);
}
