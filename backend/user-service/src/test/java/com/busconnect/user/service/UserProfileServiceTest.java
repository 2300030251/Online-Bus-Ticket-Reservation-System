package com.busconnect.user.service;

import com.busconnect.user.dto.UserDtos.UpdateProfileRequest;
import com.busconnect.user.entity.UserProfile;
import com.busconnect.user.repository.SavedPassengerRepository;
import com.busconnect.user.repository.UserProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserProfileServiceTest {

    @Mock
    private UserProfileRepository profileRepo;
    @Mock
    private SavedPassengerRepository passengerRepo;
    @InjectMocks
    private UserProfileService service;

    @Test
    void upsertFromAuthEventCreatesProfile() {
        when(profileRepo.findByEmailIgnoreCase("john@example.com")).thenReturn(Optional.empty());
        when(profileRepo.save(any(UserProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        UserProfile result = service.upsertFromAuthEvent(5L, "John Doe", "john@example.com", "9876543210", "PASSENGER");
        assertEquals("John Doe", result.getFullName());
        assertEquals("PASSENGER", result.getRole());
        assertEquals(5L, result.getAuthUserId());
    }

    @Test
    void updateProfileUpdatesCityAndPhone() {
        UserProfile existing = new UserProfile();
        existing.setId(1L);
        existing.setEmail("john@example.com");
        existing.setFullName("John");
        when(profileRepo.findByEmailIgnoreCase("john@example.com")).thenReturn(Optional.of(existing));
        when(profileRepo.save(any(UserProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        var res = service.updateProfile("john@example.com",
                new UpdateProfileRequest("John Doe", "9123456789", "MALE", null, "12 MG Road", "Bengaluru", "Karnataka"));
        assertEquals("Bengaluru", res.city());
        assertEquals("9123456789", res.phone());
    }
}
