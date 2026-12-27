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

    @Test
    void update_whenProfileExists_shouldSaveUpdatedProfile() {
        // Arrange: Create the customer's existing profile.
        Profile existingProfile = new Profile(
                1,
                "Old",
                "Customer",
                "555-111-1111",
                "old@example.com",
                "100 Old Street",
                "Old City",
                "TX",
                "11111"
        );
        // Create the new contact and shipping information.
        Profile updatedProfile = new Profile(
                1,
                "New",
                "Customer",
                "555-222-2222",
                "new@example.com",
                "200 New Street",
                "New City",
                "CA",
                "22222"
        );
        // Mock the repository to retrieve and save the profile.
        when(profileRepository.findById(1))
                .thenReturn(Optional.of(existingProfile));

        when(profileRepository.save(existingProfile))
                .thenReturn(existingProfile);

        // Act: Update the customer's profile.
        Profile result = profileService.update(1, updatedProfile);

        // Assert: Verify that all profile fields were updated.
        assertNotNull(result);
        assertSame(existingProfile, result);
        assertEquals(1, result.getUserId());
        assertEquals("New", result.getFirstName());
        assertEquals("Customer", result.getLastName());
        assertEquals("555-222-2222", result.getPhone());
        assertEquals("new@example.com", result.getEmail());
        assertEquals("200 New Street", result.getAddress());
        assertEquals("New City", result.getCity());
        assertEquals("CA", result.getState());
        assertEquals("22222", result.getZip());

        // Verify that the existing profile was retrieved and saved.
        verify(profileRepository, times(1)).findById(1);
        verify(profileRepository, times(1)).save(existingProfile);
    }
    @Test
    void update_whenSubmittedUserIdIsDifferent_shouldPreserveOriginalUserId() {
        // Arrange: Create the authenticated customer's profile.
        Profile existingProfile = new Profile(
                1,
                "Test",
                "Customer",
                "555-111-1111",
                "customer@example.com",
                "100 Test Street",
                "Test City",
                "TX",
                "11111"
        );
        // Simulate a request containing another customer's user ID.
        Profile submittedProfile = new Profile(
                3,
                "Updated",
                "Customer",
                "555-222-2222",
                "updated@example.com",
                "200 Test Street",
                "New City",
                "CA",
                "22222");

        // Only retrieve the profile belonging to the trusted user ID.
        when(profileRepository.findById(1)).thenReturn(Optional.of(existingProfile));

        when(profileRepository.save(existingProfile)).thenReturn(existingProfile);

        // Act: Update the profile using the trusted user ID.
        Profile result = profileService.update(1, submittedProfile);

        // Assert: The original user ID must remain unchanged.
        assertNotNull(result);
        assertSame(existingProfile, result);
        assertEquals(1, result.getUserId());
        assertEquals(1, existingProfile.getUserId());

        // Verify that the editable fields were still updated.
        assertEquals("Updated", result.getFirstName());
        assertEquals("updated@example.com", result.getEmail());
        assertEquals("200 Test Street", result.getAddress());

        // Verify that only the authenticated user's profile was accessed.
        verify(profileRepository, times(1)).findById(1);
        verify(profileRepository, never()).findById(3);

        // Verify that only the existing profile was saved.
        verify(profileRepository, times(1)).save(existingProfile);
        verify(profileRepository, never()).save(submittedProfile);

        verifyNoMoreInteractions(profileRepository);
    }
    @Test
    void update_whenProfileDoesNotExist_shouldThrowNotFound() {
        // Arrange: Create submitted profile information.
        Profile updatedProfile = new Profile(
                99999,
                "Test",
                "Customer",
                "555-123-4567",
                "customer@example.com",
                "123 Test Street",
                "Test City",
                "TX",
                "12345"
        );

        // Mock the repository to return no existing profile.
        when(profileRepository.findById(99999)).thenReturn(Optional.empty());

        // Act and Assert: Verify that the update throws an exception.
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                profileService.update(99999, updatedProfile));

        // Verify the expected HTTP status and exception reason.
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Profile not found", exception.getReason());

        // Verify that the correct profile was searched.
        verify(profileRepository, times(1)).findById(99999);

        // A missing profile should not be created or saved.
        verify(profileRepository, never()).save(any(Profile.class));
    }
    // Creates a reusable customer profile for validation tests.
    private Profile createTestProfile() {
        return new Profile(
                1,
                "Test",
                "Customer",
                "555-123-4567",
                "customer@example.com",
                "123 Test Street",
                "Test City",
                "TX",
                "12345");
    }
    @Test
    void update_whenProfileIsNull_shouldThrowBadRequest() {
        // Arrange: Create an existing customer profile.
        Profile existingProfile = createTestProfile();

        when(profileRepository.findById(1)).thenReturn(Optional.of(existingProfile));

        // Act and Assert: Attempt to update with a null profile.
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                profileService.update(1, null));

        // Verify the expected validation error.
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Profile information is required", exception.getReason());

        // Verify that the existing profile was not saved.
        verify(profileRepository, times(1)).findById(1);
        verify(profileRepository, never()).save(any(Profile.class));
    }
    @Test
    void update_whenProfileFieldIsNull_shouldThrowBadRequest() {
        // Arrange: Create separate existing and submitted profiles.
        Profile existingProfile = createTestProfile();
        Profile updatedProfile = createTestProfile();

        // Submit an invalid email and a changed first name.
        updatedProfile.setFirstName("Updated");
        updatedProfile.setEmail(null);

        when(profileRepository.findById(1)).thenReturn(Optional.of(existingProfile));

        // Act and Assert: Attempt to save invalid information.
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                profileService.update(1, updatedProfile));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Email cannot be null", exception.getReason());

        // Verify that validation occurred before modifying the profile.
        assertEquals("Test", existingProfile.getFirstName());
        assertEquals("customer@example.com", existingProfile.getEmail());

        // Verify that invalid information was not saved.
        verify(profileRepository, times(1)).findById(1);
        verify(profileRepository, never()).save(any(Profile.class));
    }
    @Test
    void update_whenFirstNameExceedsMaxLength_shouldThrowBadRequest() {
        // Arrange: Create an existing and submitted profile.
        Profile existingProfile = createTestProfile();
        Profile updatedProfile = createTestProfile();

        // The first name column allows a maximum of 50 characters.
        updatedProfile.setFirstName("A".repeat(51));

        when(profileRepository.findById(1)).thenReturn(Optional.of(existingProfile));

        // Act and Assert: Attempt to save an oversized first name.
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                profileService.update(1, updatedProfile));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("First name cannot exceed 50 characters", exception.getReason());

        // Verify that the original first name remains unchanged.
        assertEquals("Test", existingProfile.getFirstName());

        verify(profileRepository, times(1)).findById(1);
        verify(profileRepository, never()).save(any(Profile.class));
    }
    @Test
    void update_whenPhoneExceedsMaxLength_shouldThrowBadRequest() {
        // Arrange: Create an existing and submitted profile.
        Profile existingProfile = createTestProfile();
        Profile updatedProfile = createTestProfile();

        // The phone column allows a maximum of 20 characters.
        updatedProfile.setPhone("1".repeat(21));

        when(profileRepository.findById(1)).thenReturn(Optional.of(existingProfile));

        // Act and Assert: Attempt to save an oversized phone number.
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                profileService.update(1, updatedProfile));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Phone cannot exceed 20 characters", exception.getReason());

        // Verify that the original phone number remains unchanged.
        assertEquals("555-123-4567", existingProfile.getPhone());

        verify(profileRepository, times(1)).findById(1);
        verify(profileRepository, never()).save(any(Profile.class));
    }
    @Test
    void update_whenFieldsAreAtMaxLength_shouldSaveProfile() {
        // Arrange: Create an existing and submitted profile.
        Profile existingProfile = createTestProfile();
        Profile updatedProfile = createTestProfile();

        // Set every editable field to its maximum allowed length.
        updatedProfile.setFirstName("A".repeat(50));
        updatedProfile.setLastName("B".repeat(50));
        updatedProfile.setPhone("1".repeat(20));
        updatedProfile.setEmail("a".repeat(188) + "@example.com");
        updatedProfile.setAddress("C".repeat(200));
        updatedProfile.setCity("D".repeat(50));
        updatedProfile.setState("E".repeat(50));
        updatedProfile.setZip("2".repeat(20));

        when(profileRepository.findById(1)).thenReturn(Optional.of(existingProfile));

        when(profileRepository.save(existingProfile)).thenReturn(existingProfile);

        // Act: Update the profile using valid boundary lengths.
        Profile result = profileService.update(1, updatedProfile);

        // Assert: Verify that all maximum-length values were accepted.
        assertNotNull(result);
        assertEquals(1, result.getUserId());
        assertEquals(50, result.getFirstName().length());
        assertEquals(50, result.getLastName().length());
        assertEquals(20, result.getPhone().length());
        assertEquals(200, result.getEmail().length());
        assertEquals(200, result.getAddress().length());
        assertEquals(50, result.getCity().length());
        assertEquals(50, result.getState().length());
        assertEquals(20, result.getZip().length());

        // Verify that the valid profile was saved.
        verify(profileRepository, times(1)).findById(1);
        verify(profileRepository, times(1)).save(existingProfile);
    }
    @Test
    void update_whenProfileFieldsAreEmpty_shouldSaveProfile() {
        // Arrange: Create an existing customer profile.
        Profile existingProfile = createTestProfile();

        // The default Profile constructor initializes fields
        // to empty strings.
        Profile updatedProfile = new Profile();

        when(profileRepository.findById(1)).thenReturn(Optional.of(existingProfile));

        when(profileRepository.save(existingProfile)).thenReturn(existingProfile);

        // Act: Update the profile with empty field values.
        Profile result = profileService.update(1, updatedProfile);

        // Assert: Empty strings are allowed for incomplete profiles.
        assertNotNull(result);
        assertEquals(1, result.getUserId());
        assertEquals("", result.getFirstName());
        assertEquals("", result.getLastName());
        assertEquals("", result.getPhone());
        assertEquals("", result.getEmail());
        assertEquals("", result.getAddress());
        assertEquals("", result.getCity());
        assertEquals("", result.getState());
        assertEquals("", result.getZip());

        // Verify that the profile was saved successfully.
        verify(profileRepository, times(1)).findById(1);
        verify(profileRepository, times(1)).save(existingProfile);
    }
}
