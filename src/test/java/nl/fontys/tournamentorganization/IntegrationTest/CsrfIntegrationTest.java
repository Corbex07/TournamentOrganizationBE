package nl.fontys.tournamentorganization.IntegrationTest;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CsrfIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String REGISTER_URL = "/api/V1/auth/register";
    private static final String CSRF_URL = "/api/V1/auth/csrf";

    private static final String REQUEST_JSON = """
            {
                "username": "csrfuser",
                "email": "csrfuser@example.com",
                "password": "TestPassword123!",
                "isOrganiser": false
            }
            """;

    private Cookie getCsrfCookie() throws Exception {
        MvcResult result = mockMvc.perform(get(CSRF_URL))
                .andExpect(status().isNoContent())
                .andReturn();

        Cookie cookie = result.getResponse()
                .getCookie("XSRF-TOKEN");

        assertNotNull(cookie);

        return cookie;
    }

    @Test
    void shouldRejectRequestWithoutCsrfToken() throws Exception {
        // Act & Assert
        mockMvc.perform(post(REGISTER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectRequestWithInvalidCsrfToken() throws Exception {
        // Arrange
        Cookie csrfCookie = getCsrfCookie();

        // Act & Assert
        mockMvc.perform(post(REGISTER_URL)
                        .cookie(csrfCookie)
                        .header("X-XSRF-TOKEN", "invalid-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAcceptRequestWithValidCsrfToken() throws Exception {
        // Arrange
        Cookie csrfCookie = getCsrfCookie();

        // Act & Assert
        mockMvc.perform(post(REGISTER_URL)
                        .cookie(csrfCookie)
                        .header("X-XSRF-TOKEN", csrfCookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldReturnCsrfCookie() throws Exception {
        // Act
        Cookie csrfCookie = getCsrfCookie();

        // Assert
        assertFalse(csrfCookie.getValue().isBlank());
        assertFalse(csrfCookie.isHttpOnly());
        assertEquals("/", csrfCookie.getPath());
    }
}