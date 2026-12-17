package nl.fontys.tournamentorganization.IntegrationTest;

import jakarta.servlet.http.Cookie;
import nl.fontys.tournamentorganization.bll.Domains.TeamDomain;
import nl.fontys.tournamentorganization.bll.Domains.UserDomain;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.TeamRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.UserRepository;
import org.junit.jupiter.api.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;


import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class TeamIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private UserRepository userRepository;

    private Cookie getCsrfCookie() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/V1/auth/csrf"))
                .andExpect(status().isNoContent())
                .andReturn();

        Cookie cookie = result.getResponse().getCookie("XSRF-TOKEN");

        assertNotNull(cookie);

        return cookie;
    }

    @Test
    void shouldCreateTeam() throws Exception {
        // Arrange
        UserDomain captain = createTestUser();

        String requestJson = """
            {
                "teamName": "Test Team"
            }
            """;

        // Act
        mockMvc.perform(post("/api/V1/team")
                        .with(jwt().jwt(token ->
                                token.subject(captain.getId().toString())))
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content(requestJson))
                .andExpect(status().isCreated());

        // Assert
        TeamDomain savedTeam =
                teamRepository.findAll()
                        .stream()
                        .filter(t -> t.getTeamName().equals("Test Team"))
                        .findFirst()
                        .orElseThrow();


        assertNotNull(savedTeam.getInviteCode());
        assertTrue(savedTeam.getInviteCode().matches("[A-Z0-9]{10}"));
        assertEquals(1, savedTeam.getTeamMembers().size());
        assertEquals("Test Team", savedTeam.getTeamName());
    }


    @Test
    void shouldJoinTeam() throws Exception {
        // Arrange
        UserDomain captain = createTestUser();
        UserDomain player = createTestUser();

        TeamDomain teamDomain = createTestTeam(captain);

        String inviteCode = teamDomain.getInviteCode();

        String requestJson = """
            {
                "inviteCode": "%s"
            }
            """.formatted(inviteCode);

        // Act
        mockMvc.perform(post("/api/V1/team/join")
                        .with(jwt().jwt(token ->
                                token.subject(player.getId().toString())))
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content(requestJson))
                .andExpect(status().isNoContent());

        // Assert
        TeamDomain savedTeam =
                teamRepository.findAll()
                        .stream()
                        .filter(t -> t.getTeamName().equals("Test Team"))
                        .findFirst()
                        .orElseThrow();

        assertTrue(savedTeam.getTeamMembers().stream()
                .anyMatch(member -> member.getId().equals(captain.getId())));

        assertTrue(savedTeam.getTeamMembers().stream()
                .anyMatch(member -> member.getId().equals(player.getId())));
        assertEquals(2, savedTeam.getTeamMembers().size());
        assertEquals("Test Team", savedTeam.getTeamName());
    }

    @Test
    void shouldNotJoinTeamWithInvalidInviteCode() throws Exception {
        // Arrange
        UserDomain player = createTestUser();

        String requestJson = """
            {
                "inviteCode": "INVALID"
            }
            """;

        // Act & Assert
        mockMvc.perform(post("/api/V1/team/join")
                        .with(jwt().jwt(token ->
                                token.subject(player.getId().toString())))
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content(requestJson))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldNotAccessTeamEndpointWithoutAuthentication() throws Exception {
        // Arrange
        UserDomain captain = createTestUser();
        TeamDomain team = createTestTeam(captain);
        Cookie csrfCookie = getCsrfCookie();

        String requestJson = """
            {
                "inviteCode": "%s"
            }
            """.formatted(team.getInviteCode());

        // Act & Assert
        mockMvc.perform(post("/api/V1/team/join")
                        .cookie(csrfCookie)
                        .header("X-XSRF-TOKEN", csrfCookie.getValue())
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content(requestJson))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectInvalidTeamRequest() throws Exception {
        // Arrange
        UserDomain player = createTestUser();

        String requestJson = """
            {
                "inviteCode": ""
            }
            """;

        // Act & Assert
        mockMvc.perform(post("/api/V1/team/join")
                        .with(jwt().jwt(token ->
                                token.subject(player.getId().toString())))
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content(requestJson))
                .andExpect(status().isBadRequest());
    }



    private UserDomain createTestUser() {
        UserDomain user = new UserDomain(
                null,
                "testorganizer",
                "organizer@test.com",
                "password"
        );

        return userRepository.save(user);
    }

    private TeamDomain createTestTeam(
            UserDomain captain
    ) {
        TeamDomain teamDomain = new TeamDomain(
                null,
                "Test Team",
                captain,
                "TEST123",
                new ArrayList<UserDomain>()

        );

        teamDomain.addMember(captain);

        return teamRepository.save(teamDomain);
    }

}
