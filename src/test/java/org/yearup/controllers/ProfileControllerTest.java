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
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import static org.junit.jupiter.api.Assertions.*;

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
    // Creates a reusable JSON request body for profile update tests.
    private String createProfileJson(int userId) {
        return """
                {
                    "userId": %d,
                    "firstName": "Updated",
                    "lastName": "Customer",
                    "phone": "555-987-6543",
                    "email": "updated@example.com",
                    "address": "456 Updated Street",
                    "city": "Test City",
                    "state": "CA",
                    "zip": "94596"
                }
                """.formatted(userId);
    }
    @Test
    void updateProfile_whenRequestIsValid_shouldReturnUpdatedProfile() throws Exception {
        // Arrange: Mock the authenticated customer.
        User user = mock(User.class);

        when(user.getId()).thenReturn(1);
        when(userService.getByUserName("user")).thenReturn(user);

        // Create the expected updated profile.
        Profile updatedProfile = new Profile(
                1,
                "Updated",
                "Customer",
                "555-987-6543",
                "updated@example.com",
                "456 Updated Street",
                "Test City",
                "CA",
                "94596"
        );
        when(profileService.update(eq(1), any(Profile.class))).thenReturn(updatedProfile);
        // Act and Assert: Submit the profile update request.
        mockMvc.perform(put("/profile")
                        .principal(() -> "user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createProfileJson(1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.firstName").value("Updated"))
                .andExpect(jsonPath("$.lastName").value("Customer"))
                .andExpect(jsonPath("$.phone").value("555-987-6543"))
                .andExpect(jsonPath("$.email").value("updated@example.com"))
                .andExpect(jsonPath("$.address").value("456 Updated Street"))
                .andExpect(jsonPath("$.city").value("Test City"))
                .andExpect(jsonPath("$.state").value("CA"))
                .andExpect(jsonPath("$.zip").value("94596"));

        // Capture the profile submitted to the service.
        ArgumentCaptor<Profile> profileCaptor = ArgumentCaptor.forClass(Profile.class);

        verify(profileService, times(1)).update(eq(1), profileCaptor.capture());

        Profile submittedProfile = profileCaptor.getValue();

        // Verify that the JSON request was correctly deserialized.
        assertEquals(1, submittedProfile.getUserId());
        assertEquals("Updated", submittedProfile.getFirstName());
        assertEquals("Customer", submittedProfile.getLastName());
        assertEquals("555-987-6543", submittedProfile.getPhone());
        assertEquals("updated@example.com", submittedProfile.getEmail());
        assertEquals("456 Updated Street", submittedProfile.getAddress());
        assertEquals("Test City", submittedProfile.getCity());
        assertEquals("CA", submittedProfile.getState());
        assertEquals("94596", submittedProfile.getZip());

        verify(userService, times(1)).getByUserName("user");
        verifyNoMoreInteractions(profileService);
    }
    @Test
    void updateProfile_whenSubmittedUserIdIsDifferent_shouldUseAuthenticatedUserId() throws Exception {
        // Arrange: Mock the authenticated regular customer.
        User user = mock(User.class);

        when(user.getId()).thenReturn(1);
        when(userService.getByUserName("user")).thenReturn(user);

        // The service returns the authenticated customer's profile.
        Profile updatedProfile = new Profile(
                1,
                "Updated",
                "Customer",
                "555-987-6543",
                "updated@example.com",
                "456 Updated Street",
                "Test City",
                "CA",
                "94596"
        );
        when(profileService.update(eq(1), any(Profile.class)))
                .thenReturn(updatedProfile);

        // Act and Assert: Submit George's ID while authenticated as user.
        mockMvc.perform(put("/profile")
                        .principal(() -> "user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createProfileJson(3)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.firstName").value("Updated"));

        // Capture the submitted profile information.
        ArgumentCaptor<Profile> profileCaptor =
                ArgumentCaptor.forClass(Profile.class);

        // Verify that the trusted user ID was passed to the service.
        verify(profileService, times(1))
                .update(eq(1), profileCaptor.capture());

        // Confirm that the request actually contained George's ID.
        assertEquals(3, profileCaptor.getValue().getUserId());

        // Verify that George's profile was never targeted.
        verify(profileService, never())
                .update(eq(3), any(Profile.class));

        verify(userService, times(1)).getByUserName("user");
        verifyNoMoreInteractions(profileService);
    }
    @Test
    void updateProfile_whenProfileIsInvalid_shouldReturnBadRequest() throws Exception {
        // Arrange: Mock the authenticated customer.
        User user = mock(User.class);

        when(user.getId()).thenReturn(1);
        when(userService.getByUserName("user")).thenReturn(user);

        // Create a request containing a null email address.
        String invalidJson = createProfileJson(1)
                .replace("\"updated@example.com\"", "null");

        // Simulate the service rejecting invalid information.
        when(profileService.update(eq(1), any(Profile.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email cannot be null"));

        // Act and Assert: Verify the HTTP 400 response.
        mockMvc.perform(put("/profile").principal(() -> "user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson)).andExpect(status().isBadRequest());

        // Capture and verify the invalid profile information.
        ArgumentCaptor<Profile> profileCaptor = ArgumentCaptor.forClass(Profile.class);

        verify(profileService, times(1))
                .update(eq(1), profileCaptor.capture());

        assertNull(profileCaptor.getValue().getEmail());

        verify(userService, times(1)).getByUserName("user");
    }
    @Test
    void updateProfile_whenProfileDoesNotExist_shouldReturnNotFound() throws Exception {
        // Arrange: Mock the authenticated customer.
        User user = mock(User.class);

        when(user.getId()).thenReturn(1);
        when(userService.getByUserName("user")).thenReturn(user);

        // Simulate a missing profile in the service.
        when(profileService.update(eq(1), any(Profile.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Profile not found"));

        // Act and Assert: Verify the HTTP 404 response.
        mockMvc.perform(put("/profile").principal(() -> "user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createProfileJson(1)))
                .andExpect(status().isNotFound());
        // Verify that the authenticated user's profile was targeted.
        verify(userService, times(1)).getByUserName("user");

        verify(profileService, times(1))
                .update(eq(1), any(Profile.class));
    }
    @Test
    void updateProfile_whenRequestBodyIsMissing_shouldReturnBadRequest() throws Exception {
        // Act and Assert: Submit a PUT request without a body.
        mockMvc.perform(put("/profile").principal(() -> "user")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
        // Invalid requests should be rejected before calling services.
        verifyNoInteractions(userService, profileService);
    }
    @Test
    void updateProfile_whenJsonIsMalformed_shouldReturnBadRequest() throws Exception {
        // Arrange: Create an incomplete JSON request.
        String malformedJson = "{\"firstName\":";
        // Act and Assert: Verify that malformed JSON is rejected.
        mockMvc.perform(put("/profile").principal(() -> "user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedJson)).andExpect(status().isBadRequest());
        // Verify that neither service was called.
        verifyNoInteractions(userService, profileService);
    }
}
