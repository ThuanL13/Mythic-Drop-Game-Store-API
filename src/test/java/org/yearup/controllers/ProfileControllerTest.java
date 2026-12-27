package org.yearup.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ProfileControllerTest {
    // Mock the profile service to avoid accessing the database.
    @Mock
    private ProfileService profileService;

    // Mock the user service to simulate authenticated users.
    @Mock
    private UserService userService;

    // Inject the mocked services into the controller.
    @InjectMocks
    private ProfileController profileController;

    // MockMvc allows us to simulate HTTP requests.
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        // Configure MockMvc using the profile controller.
        mockMvc = MockMvcBuilders.standaloneSetup(profileController).build();
    }
    @Test
    void getProfile_whenUserIsAuthenticated_shouldReturnProfile() throws Exception {
        // Arrange: Mock the authenticated customer.
        User user = mock(User.class);

        when(user.getId()).thenReturn(1);
        when(userService.getByUserName("user")).thenReturn(user);

        // Create fictional profile information.
        Profile profile = new Profile(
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
        // Mock the profile service response.
        when(profileService.getByUserId(1)).thenReturn(profile);

        // Act and Assert: Retrieve the authenticated user's profile.
        mockMvc.perform(get("/profile")
                        .principal(() -> "user"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.firstName").value("Test"))
                .andExpect(jsonPath("$.lastName").value("Customer"))
                .andExpect(jsonPath("$.phone").value("555-123-4567"))
                .andExpect(jsonPath("$.email").value("customer@example.com"))
                .andExpect(jsonPath("$.address").value("123 Test Street"))
                .andExpect(jsonPath("$.city").value("Test City"))
                .andExpect(jsonPath("$.state").value("TX"))
                .andExpect(jsonPath("$.zip").value("12345"));

        // Verify that the correct authenticated user was resolved.
        verify(userService, times(1)).getByUserName("user");

        // Verify that only the customer's own profile was retrieved.
        verify(profileService, times(1)).getByUserId(1);
        verifyNoMoreInteractions(profileService);
    }
    @Test
    void getProfile_whenDifferentUserIsAuthenticated_shouldReturnOwnProfile() throws Exception {
        // Arrange: Mock George's authenticated account.
        User george = mock(User.class);

        when(george.getId()).thenReturn(3);
        when(userService.getByUserName("george")).thenReturn(george);

        // Create George's profile information.
        Profile profile = new Profile(
                3,
                "George",
                "Jetson",
                "800-555-9876",
                "george.jetson@email.com",
                "123 Birch Parkway",
                "Dallas",
                "TX",
                "75051"
        );
        when(profileService.getByUserId(3)).thenReturn(profile);

        // Act and Assert: Retrieve George's own profile.
        mockMvc.perform(get("/profile")
                        .principal(() -> "george"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(3))
                .andExpect(jsonPath("$.firstName").value("George"))
                .andExpect(jsonPath("$.lastName").value("Jetson"))
                .andExpect(jsonPath("$.phone").value("800-555-9876"))
                .andExpect(jsonPath("$.email").value("george.jetson@email.com"))
                .andExpect(jsonPath("$.address").value("123 Birch Parkway"))
                .andExpect(jsonPath("$.city").value("Dallas"))
                .andExpect(jsonPath("$.state").value("TX"))
                .andExpect(jsonPath("$.zip").value("75051"));

        // Verify that George's account was resolved.
        verify(userService, times(1)).getByUserName("george");

        // Verify that only George's profile was requested.
        verify(profileService, times(1)).getByUserId(3);
        verify(profileService, never()).getByUserId(1);
        verifyNoMoreInteractions(profileService);
    }
    @Test
    void getProfile_whenProfileDoesNotExist_shouldReturnNotFound() throws Exception {
        // Arrange: Mock an authenticated user without a profile.
        User user = mock(User.class);

        when(user.getId()).thenReturn(1);
        when(userService.getByUserName("user")).thenReturn(user);

        // Simulate the profile service throwing a 404 exception.
        when(profileService.getByUserId(1)).thenThrow(new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Profile not found"));

        // Act and Assert: Verify the HTTP 404 response.
        mockMvc.perform(get("/profile")
                        .principal(() -> "user"))
                .andExpect(status().isNotFound());

        // Verify that the correct account and profile were requested.
        verify(userService, times(1)).getByUserName("user");
        verify(profileService, times(1)).getByUserId(1);
        verifyNoMoreInteractions(profileService);
    }
}
