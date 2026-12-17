package nl.fontys.tournamentorganization.IntegrationTest;

import jakarta.transaction.Transactional;
import nl.fontys.tournamentorganization.bll.Domains.TournamentDomain;
import nl.fontys.tournamentorganization.bll.Domains.UserDomain;
import nl.fontys.tournamentorganization.bll.enums.Roles;
import nl.fontys.tournamentorganization.bll.enums.TournamentStatus;
import nl.fontys.tournamentorganization.bll.services.TournamentService;
import nl.fontys.tournamentorganization.dal.Entities.Tournament;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.TournamentRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.UserRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Jpa.JpaTournamentRepository;
import org.junit.jupiter.api.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;


import java.time.LocalDateTime;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TournamentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JpaTournamentRepository jpaTournamentRepository;


    @Test
    void shouldCreateTournament() throws Exception {
        // Arrange
        UserDomain organiser = createTestUser();

        String requestJson = """
            {
                "name": "Test Tournament",
                "maxCapacity": 8,
                "registrationDeadline": "%s",
                "startDate": "%s",
                "roundDurationHours": 24
            }
            """.formatted(
                LocalDateTime.now().plusDays(7),
                LocalDateTime.now().plusDays(14)
        );

        // Act
        mockMvc.perform(post("/api/V1/tournaments")
                        .with(jwt().jwt(token ->
                                token.subject(organiser.getId().toString()))
                                .authorities(new SimpleGrantedAuthority(
                                        "ROLE_Organiser")))
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content(requestJson))
                .andExpect(status().isCreated());

        // Assert
        TournamentDomain createdTournament =
                tournamentRepository.findAll()
                        .stream()
                        .filter(t -> t.getName().equals("Test Tournament"))
                        .findFirst()
                        .orElseThrow();

        assertEquals(8, createdTournament.getMaxCapacity());
        assertEquals(24, createdTournament.getRoundDurationHours());
    }

    @Test
    void shouldGetAllActive() throws Exception {
        // Arrange
        UserDomain organiser = createTestUser();

        createTestTournament(
                organiser,
                "Active Test Tournament"
        );

        TournamentDomain expiredTournament =
                new TournamentDomain(
                        null,
                        "Expired Test Tournament",
                        organiser,
                        null,
                        8,
                        LocalDateTime.now().minusDays(7),
                        LocalDateTime.now().minusDays(1),
                        24,
                        TournamentStatus.Open
                );

        tournamentRepository.save(expiredTournament);

        // Act + Assert
        mockMvc.perform(get("/api/V1/tournaments/active"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        containsString("Active Test Tournament")))
                .andExpect(content().string(
                        not(containsString("Expired Test Tournament"))));
    }

    @Test
    void shouldGetAll() throws Exception {
        // Arrange
        UserDomain organiser = createTestUser();

        createTestTournament(organiser, "Test Tournament A");
        createTestTournament(organiser, "Test Tournament B");

        // Act + Assert
        mockMvc.perform(get("/api/V1/tournaments"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        containsString("Test Tournament A")))
                .andExpect(content().string(
                        containsString("Test Tournament B")));
    }

    @Test
    void shouldGetTournamentById() throws Exception {
        // Arrange
        UserDomain organiser = createTestUser();

        TournamentDomain tournament =
                createTestTournament(organiser, "Test Tournament");

        // Act + Assert
        mockMvc.perform(get(
                        "/api/V1/tournaments/{id}",
                        tournament.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id")
                        .value(tournament.getId()))
                .andExpect(jsonPath("$.name")
                        .value("Test Tournament"));
    }

    @Test
    void shouldDeleteTournamentById() throws Exception {
        //Arrange
        UserDomain user = new UserDomain(1L,"testorganizer","organizer@test.com", "password");

        UserDomain savedUser = userRepository.save(user);
        Long organiserId = savedUser.getId();

        TournamentDomain tournamentDomain = new TournamentDomain(1L,"Test Tournament", user, null, 8, LocalDateTime.now().plusDays(7),LocalDateTime.now().plusDays(8), 24, TournamentStatus.Open);

        TournamentDomain savedTournament = tournamentRepository.save(tournamentDomain);
        Long tournamentId = savedTournament.getId();

        //Act + Assert
        mockMvc.perform(delete("/api/V1/tournaments/{id}", tournamentId)
                        .with(jwt().jwt(token ->
                         token.subject(organiserId.toString()))
                                .authorities(new SimpleGrantedAuthority(
                                        "ROLE_Organiser")))).andExpect(status().isNoContent());

        Tournament deletedTournament =
                jpaTournamentRepository.findById(tournamentId)
                        .orElseThrow();

        assertNotNull(deletedTournament.getDeletedAt());


    }

    @Test
    void shouldUpdateTournament() throws Exception {
        // Arrange
        UserDomain organiser = createTestUser();

        TournamentDomain tournament =
                createTestTournament(organiser, "Test Tournament");

        Long tournamentId = tournament.getId();

        String requestJson = """
            {
                "name": "Updated Tournament",
                "maxCapacity": 16,
                "description": "Updated description",
                "registrationDeadline": "%s",
                "startDate": "%s",
                "roundDurationHours": 12
            }
            """.formatted(
                LocalDateTime.now().plusDays(7),
                LocalDateTime.now().plusDays(14)
        );

        // Act
        mockMvc.perform(patch(
                        "/api/V1/tournaments/{id}",
                        tournamentId)
                        .with(jwt().jwt(token ->
                                token.subject(organiser.getId().toString()))
                                .authorities(new SimpleGrantedAuthority(
                                        "ROLE_Organiser")))

                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content(requestJson))
                .andExpect(status().isNoContent());

        // Assert
        TournamentDomain updated =
                tournamentRepository.findById(tournamentId)
                        .orElseThrow();

        assertEquals("Updated Tournament", updated.getName());
        assertEquals("Updated description", updated.getDescription());
        assertEquals(16, updated.getMaxCapacity());
        assertEquals(12, updated.getRoundDurationHours());
    }

    @Test
    void shouldRejectInvalidTournamentCapacity() throws Exception {
        // Arrange
        UserDomain organiser = createTestUser();

        String requestJson = """
            {
                "name": "Invalid Tournament",
                "maxCapacity": 1,
                "registrationDeadline": "%s",
                "startDate": "%s",
                "roundDurationHours": 24
            }
            """.formatted(
                LocalDateTime.now().plusDays(7),
                LocalDateTime.now().plusDays(14)
        );

        // Act + Assert
        mockMvc.perform(post("/api/V1/tournaments")
                        .with(jwt().jwt(token ->
                                token.subject(organiser.getId().toString()))
                                .authorities(new SimpleGrantedAuthority(
                                        "ROLE_Organiser")))
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content(requestJson))
                .andExpect(status().isBadRequest());

        assertTrue(
                tournamentRepository.findAll()
                        .stream()
                        .noneMatch(t ->
                                t.getName().equals("Invalid Tournament"))
        );
    }

    @Test
    void shouldRejectUnauthenticatedTournamentCreation()
            throws Exception {

        String requestJson = """
            {
                "name": "Unauthorized Tournament",
                "maxCapacity": 8,
                "registrationDeadline": "%s",
                "startDate": "%s",
                "roundDurationHours": 24
            }
            """.formatted(
                LocalDateTime.now().plusDays(7),
                LocalDateTime.now().plusDays(14)
        );

        mockMvc.perform(post("/api/V1/tournaments")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content(requestJson))
                .andExpect(status().is4xxClientError());

        assertTrue(
                tournamentRepository.findAll()
                        .stream()
                        .noneMatch(t ->
                                t.getName().equals("Unauthorized Tournament"))
        );
    }

    private UserDomain createTestUser() {
        UserDomain user = new UserDomain(
                null,
                "testorganizer",
                "organizer@test.com",
                "password",
                Roles.Organiser
        );

        return userRepository.save(user);
    }

    private TournamentDomain createTestTournament(
            UserDomain organiser,
            String name
    ) {
        TournamentDomain tournament = new TournamentDomain(
                null,
                name,
                organiser,
                null,
                8,
                LocalDateTime.now().plusDays(7),
                LocalDateTime.now().plusDays(14),
                24,
                TournamentStatus.Open
        );

        return tournamentRepository.save(tournament);
    }




}