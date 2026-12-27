package org.yearup.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("/profile")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ProfileController {
    private final ProfileService profileService;
    private final UserService userService;

    // Constructor injection provides access to both services.
    public ProfileController(ProfileService profileService, UserService userService) {
        this.profileService = profileService;
        this.userService = userService;
    }
    // Retrieves the currently authenticated customer's profile.
    @GetMapping
    public Profile getProfile(Principal principal) {
        // Retrieve the username from the authenticated request.
        String userName = principal.getName();

        // Find the user associated with the authenticated username.
        User user = userService.getByUserName(userName);

        // Retrieve the trusted user ID from the existing account.
        int userId = user.getId();

        // Return only the authenticated customer's profile.
        return profileService.getByUserId(userId);
    }
    // Updates the currently authenticated customer's profile.
    @PutMapping
    public Profile updateProfile(@RequestBody Profile profile, Principal principal) {
        // Retrieve the username from the authenticated request.
        String userName = principal.getName();

        // Find the user associated with the authenticated username.
        User user = userService.getByUserName(userName);

        // Use the authenticated user ID instead of the submitted ID.
        int userId = user.getId();

        // Update and return only the customer's own profile.
        return profileService.update(userId, profile);
    }
}
