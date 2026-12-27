package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {
    // Mock the repository so tests do not modify MySQL.
    @Mock
    private ProfileRepository profileRepository;
    // Inject the mocked repository into the service.
    @InjectMocks
    private ProfileService profileService;

    @Test
    void getByUserId_whenProfileExists_shouldReturnProfile() {
        // Arrange: Create a fictional customer profile.
        Profile expectedProfile = new Profile(
                1,
                "Test",
                "Customer",
                "555-123-4567",
                "customer@example.com",
                "123 Test Street",
                "Test City",
                "TX",
                "12345"
        );

        // Mock the repository to return the existing profile.
        when(profileRepository.findById(1)).thenReturn(Optional.of(expectedProfile));

        // Act: Retrieve the customer's profile.
        Profile result = profileService.getByUserId(1);

        // Assert: Verify the correct profile was returned.
        assertNotNull(result);
        assertSame(expectedProfile, result);
        assertEquals(1, result.getUserId());
        assertEquals("Test", result.getFirstName());
        assertEquals("Customer", result.getLastName());
        assertEquals("555-123-4567", result.getPhone());
        assertEquals("customer@example.com", result.getEmail());
        assertEquals("123 Test Street", result.getAddress());
        assertEquals("Test City", result.getCity());
        assertEquals("TX", result.getState());
        assertEquals("12345", result.getZip());

        // Verify that the repository searched for the correct user.
        verify(profileRepository, times(1)).findById(1);

        // Retrieving a profile should not modify the database.
        verify(profileRepository, never()).save(any(Profile.class));
    }
    @Test
    void getByUserId_whenProfileDoesNotExist_shouldThrowNotFound() {
        // Arrange: Mock a user ID without an existing profile.
        when(profileRepository.findById(99999)).thenReturn(Optional.empty());

        // Act and Assert: Verify that retrieval throws an exception.
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                profileService.getByUserId(99999));

        // Verify the HTTP status and exception reason.
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Profile not found", exception.getReason());

        // Verify that the correct user ID was searched.
        verify(profileRepository, times(1)).findById(99999);

        // A missing profile should not cause a database modification.
        verify(profileRepository, never()).save(any(Profile.class));
    }
}
