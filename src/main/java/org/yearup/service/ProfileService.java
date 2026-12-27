
package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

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
}
