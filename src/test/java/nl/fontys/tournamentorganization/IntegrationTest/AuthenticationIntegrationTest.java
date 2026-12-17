package nl.fontys.tournamentorganization.IntegrationTest;

import jakarta.servlet.http.Cookie;
import nl.fontys.tournamentorganization.bll.Domains.UserDomain;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthenticationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Cookie getCsrfCookie() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/V1/auth/csrf"))
                .andExpect(status().isNoContent())
                .andReturn();

        Cookie cookie = result.getResponse().getCookie("XSRF-TOKEN");

        assertNotNull(cookie);

        return cookie;
    }

    @Test
    void shouldRegisterUser() throws Exception {

        Cookie csrfCookie = getCsrfCookie();

        // Arrange
        String requestJson = """
            {
                "username": "testuser",
                "email": "testuser@example.com",
                "password": "TestPassword123!",
                "isOrganiser": false
            }
            """;

        // Act
        mockMvc.perform(post("/api/V1/auth/register")
                        .cookie(csrfCookie)
                        .header("X-XSRF-TOKEN", csrfCookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated());

        // Assert
        UserDomain savedUser = userRepository.findByEmail("testuser@example.com")
                .orElseThrow(() ->
                        new AssertionError("User was not saved in the database"));

        assertEquals("testuser", savedUser.getUsername());
        assertEquals("testuser@example.com", savedUser.getEmail());
    }

    @Test
    void shouldLoginWithValidCredentials() throws Exception {

        Cookie csrfCookie = getCsrfCookie();

        // Arrange
        String rawPassword = "TestPassword123!";

        UserDomain user = new UserDomain(
                null,
                "testorganizer",
                "organizer@test.com",
                passwordEncoder.encode(rawPassword)
        );

        userRepository.save(user);

        String loginJson = """
            {
                "email": "organizer@test.com",
                "password": "TestPassword123!"
            }
            """;

        // Act + Assert
        mockMvc.perform(post("/api/V1/auth/login")
                        .cookie(csrfCookie)
                        .header("X-XSRF-TOKEN", csrfCookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("accessToken"))
                .andExpect(cookie().httpOnly("accessToken", true));
    }

    @Test
    void shouldRejectLoginInvalidCredentials() throws Exception {

        Cookie csrfCookie = getCsrfCookie();
        // Arrange
        String rawPassword = "CorrectPassword123!";

        UserDomain user = new UserDomain(
                null,
                "testorganizer",
                "organizer@test.com",
                passwordEncoder.encode(rawPassword)
        );

        userRepository.save(user);

        String loginJson = """
            {
                "email": "organizer@test.com",
                "password": "WrongPassword123!"
            }
            """;

        // Act + Assert
        mockMvc.perform(post("/api/V1/auth/login")
                        .cookie(csrfCookie)
                        .header("X-XSRF-TOKEN", csrfCookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isInternalServerError())
                .andExpect(cookie().doesNotExist("jwt"));
    }

    @Test
    void shouldAccessProtectedEndpointWithValidJwt()
            throws Exception {

        Cookie csrfCookie = getCsrfCookie();

        // Arrange
        String password = "TestPassword123!";

        UserDomain user = new UserDomain(
                null,
                "testorganizer",
                "organizer@test.com",
                passwordEncoder.encode(password)
        );

        userRepository.save(user);

        String loginJson = """
            {
                "email": "organizer@test.com",
                "password": "TestPassword123!"
            }
            """;

        // Act
        MvcResult loginResult = mockMvc.perform(
                        post("/api/V1/auth/login")
                                .cookie(csrfCookie)
                                .header("X-XSRF-TOKEN", csrfCookie.getValue())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginJson))
                .andExpect(status().isOk())
                .andReturn();

        Cookie jwtCookie = loginResult.getResponse()
                .getCookie("accessToken");

        assertNotNull(jwtCookie);

        // Act + Assert
        mockMvc.perform(get("/api/V1/tournaments")
                        .cookie(jwtCookie))
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectProtectedEndpointWithoutJwt()
            throws Exception {
        Cookie csrfCookie = getCsrfCookie();
        // Act + Assert
        mockMvc.perform(post("/api/V1/tournaments")
                .cookie(csrfCookie)
                .header("X-XSRF-TOKEN", csrfCookie.getValue()))
                .andExpect(status().isUnauthorized());

    }
}