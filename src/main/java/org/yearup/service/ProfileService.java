
package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {
    private final ProfileRepository profileRepository;
    // Constructor injection provides access to the profile repository.
    public ProfileService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }
    // Creates a profile when a new customer registers.
    public Profile create(Profile profile) {
        return profileRepository.save(profile);
    }
    // Retrieves the profile belonging to the specified user.
    public Profile getByUserId(int userId) {
        // Search for the profile using the user's ID.
        // Return HTTP 404 if the profile does not exist.
        return profileRepository.findById(userId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));
    }
    // Updates the profile belonging to the specified user.
    @Transactional
    public Profile update(int userId, Profile profile) {
        // Retrieve the existing profile using the trusted user ID.
        Profile existingProfile = getByUserId(userId);

        // Validate the submitted profile before modifying any fields.
        validateProfile(profile);

        // Update only the customer's editable profile information.
        existingProfile.setFirstName(profile.getFirstName());
        existingProfile.setLastName(profile.getLastName());
        existingProfile.setPhone(profile.getPhone());
        existingProfile.setEmail(profile.getEmail());
        existingProfile.setAddress(profile.getAddress());
        existingProfile.setCity(profile.getCity());
        existingProfile.setState(profile.getState());
        existingProfile.setZip(profile.getZip());

        // Preserve the existing user ID to protect profile ownership.

        // Save the updated profile and return the persisted result.
        return profileRepository.save(existingProfile);
    }
    // Validates all editable profile fields before saving.
    private void validateProfile(Profile profile) {
        // Reject a missing profile object.
        if (profile == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Profile information is required");
        }

        // Validate each field using its database column length.
        validateField(profile.getFirstName(), "First name", 50);
        validateField(profile.getLastName(), "Last name", 50);
        validateField(profile.getPhone(), "Phone", 20);
        validateField(profile.getEmail(), "Email", 200);
        validateField(profile.getAddress(), "Address", 200);
        validateField(profile.getCity(), "City", 50);
        validateField(profile.getState(), "State", 50);
        validateField(profile.getZip(), "ZIP code", 20);
    }
    // Ensures a field is not null and fits its database column.
    private void validateField(String value, String fieldName, int maxLength) {
        // Database profile fields cannot contain null values.
        if (value == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " cannot be null");
        }

        // Prevent values from exceeding the database column length.
        if (value.length() > maxLength) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " cannot exceed "
                            + maxLength + " characters");
        }
    }

}
