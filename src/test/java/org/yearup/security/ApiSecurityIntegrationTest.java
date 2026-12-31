package org.yearup.security;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.yearup.repository.UserRepository;
import org.yearup.repository.ProfileRepository;
import org.yearup.models.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.jdbc.core.JdbcTemplate;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {"spring.datasource.url=jdbc:h2:mem:security_it;DB_CLOSE_DELAY=-1",
       "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa",
       "spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop",
       "spring.sql.init.mode=never"})
class ApiSecurityIntegrationTest {
    @LocalServerPort int port;
    @Autowired UserRepository users;
    @Autowired ProfileRepository profiles;
    @Autowired PasswordEncoder passwords;
    @Autowired JdbcTemplate jdbc;
    private final HttpClient client = HttpClient.newHttpClient();

    private HttpResponse<String> request(String method, String path, String body, String token)
            throws Exception {
        var b = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        if (token != null) b.header("Authorization", "Bearer " + token);
        if (body != null) b.header("Content-Type", "application/json");
        return client.send(b.method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private String login(String name, String password) throws Exception {
        var result = request("POST", "/login",
                "{\"username\":\"" + name + "\",\"password\":\"" + password + "\"}", null);
        assertEquals(200, result.statusCode());
        return result.headers().firstValue("Authorization").orElseThrow().substring(7);
    }

    @Test void publicCatalogAndPrivateResources() throws Exception {
        assertEquals(200, request("GET", "/products", null, null).statusCode());
        assertEquals(200, request("GET", "/categories", null, null).statusCode());
        for (String path : new String[]{"/profile", "/cart", "/orders", "/orders/1"}) {
            assertEquals(401, request("GET", path, null, null).statusCode());
            assertEquals(401, request("GET", path, null, "invalid.token.value").statusCode());
        }
    }

    @Test void registrationCannotGrantAdminAndCreatesProfile() throws Exception {
        String name = "qa-" + UUID.randomUUID();
        String json = "{\"username\":\"" + name + "\",\"password\":\"Testpass123!\","
                + "\"confirmPassword\":\"Testpass123!\",\"role\":\"ROLE_ADMIN\"}";
        var response = request("POST", "/register", json, null);
        assertEquals(201, response.statusCode());
        assertFalse(response.body().contains("ROLE_ADMIN"));
        assertFalse(response.body().contains("Testpass123!"));
        User saved = users.findByUsername(name);
        assertNotNull(saved);
        assertEquals("ROLE_USER", saved.getRole());
        assertTrue(passwords.matches("Testpass123!", saved.getPassword()));
        assertTrue(profiles.existsById(saved.getId()));
        assertEquals(409, request("POST", "/register", json, null).statusCode());
        String token = login(name, "Testpass123!");
        assertEquals(200, request("GET", "/profile", null, token).statusCode());
        assertEquals(403, request("POST", "/categories", "{\"name\":\"QA\"}", token).statusCode());
    }

    @Test void mismatchedPasswordAndUnknownLoginAreRejected() throws Exception {
        String name = "qa-" + UUID.randomUUID();
        assertEquals(400, request("POST", "/register",
                "{\"username\":\"" + name + "\",\"password\":\"Testpass123!\","
                        + "\"confirmPassword\":\"Different123!\"}", null).statusCode());
        assertFalse(users.existsByUsername(name));
        assertEquals(401, request("POST", "/login",
                "{\"username\":\"" + name + "\",\"password\":\"Wrongpassword!\"}", null).statusCode());
        assertEquals(400, request("POST", "/login", "{}", null).statusCode());
    }

    @Test void administratorCanCreateAndDeleteCategory() throws Exception {
        String name = "qa-" + UUID.randomUUID();
        users.saveAndFlush(new User(0, name, passwords.encode("Testpass123!"), "ROLE_ADMIN"));
        String token = login(name, "Testpass123!");
        var created = request("POST", "/categories", "{\"name\":\"QA temporary\"}", token);
        assertEquals(201, created.statusCode());
        var m = Pattern.compile("\"categoryId\"\\s*:\\s*(\\d+)").matcher(created.body());
        assertTrue(m.find());
        assertEquals(204, request("DELETE", "/categories/" + m.group(1), null, token).statusCode());
    }

    @Test void corsRejectsUnapprovedOrigin() throws Exception {
        var allowed = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/products"))
                .header("Origin", "http://localhost:63342").GET().build();
        assertEquals("http://localhost:63342", client.send(allowed, HttpResponse.BodyHandlers.ofString())
                .headers().firstValue("Access-Control-Allow-Origin").orElseThrow());
        var denied = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/products"))
                .header("Origin", "https://unapproved.example").GET().build();
        assertEquals(403, client.send(denied, HttpResponse.BodyHandlers.ofString()).statusCode());
    }
}
