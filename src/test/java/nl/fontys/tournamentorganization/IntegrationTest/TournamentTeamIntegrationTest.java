package nl.fontys.tournamentorganization.IntegrationTest;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import nl.fontys.tournamentorganization.Api.DTOs.Team.CreateTeamRequestDTO;
import nl.fontys.tournamentorganization.Api.DTOs.Team.JoinTeamRequestDTO;
import nl.fontys.tournamentorganization.Api.Exceptions.TeamInTournamentException;
import nl.fontys.tournamentorganization.Api.Exceptions.UserNotCaptainException;
import nl.fontys.tournamentorganization.bll.Domains.TeamDomain;
import nl.fontys.tournamentorganization.bll.Domains.TournamentDomain;
import nl.fontys.tournamentorganization.bll.Domains.UserDomain;
import nl.fontys.tournamentorganization.bll.enums.Roles;
import nl.fontys.tournamentorganization.bll.enums.TournamentStatus;
import nl.fontys.tournamentorganization.bll.services.TeamService;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.TeamRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.TournamentRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.TournamentTeamRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TournamentTeamIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private TournamentTeamRepository tournamentTeamRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TeamService teamService;

    @Autowired
    private EntityManager entityManager;

    private static final String BASE_URL =
            "/api/V1/tournaments/{tournamentId}/teams";


    @Test
    void shouldRegisterTeam() throws Exception {
        // Arrange
        TeamDomain team = createTestTeam(5);
        TournamentDomain tournament = createTestTournament();

        // Act
        registerTeam(tournament, team, team.getTeamCaptain())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.tournamentId")
                        .value(tournament.getId()))
                .andExpect(jsonPath("$.teamId")
                        .value(team.getTeamId()))
                .andExpect(jsonPath("$.teamName")
                        .value(team.getTeamName()))
                .andExpect(jsonPath("$.registeredAt").isNotEmpty());

        // Assert
        flushAndClear();

        assertTrue(
                tournamentTeamRepository.existsByTournament_IdAndTeam_Id(
                        tournament.getId(),
                        team.getTeamId())
        );

        assertEquals(
                1L,
                tournamentTeamRepository.countByTournament_Id(
                        tournament.getId())
        );
    }


    @Test
    void shouldGetRegisteredTeams() throws Exception {
        // Arrange
        TeamDomain team = createTestTeam(5);
        TournamentDomain tournament = createTestTournament();

        registerTeam(tournament, team, team.getTeamCaptain())
                .andExpect(status().isCreated());

        flushAndClear();

        // Act + Assert
        mockMvc.perform(get(BASE_URL, tournament.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].teamId")
                        .value(team.getTeamId()))
                .andExpect(jsonPath("$[0].teamName")
                        .value(team.getTeamName()));
    }


    @Test
    void shouldGetRegisteredTeamById() throws Exception {
        // Arrange
        TeamDomain team = createTestTeam(5);
        TournamentDomain tournament = createTestTournament();

        registerTeam(tournament, team, team.getTeamCaptain())
                .andExpect(status().isCreated());

        flushAndClear();

        // Act + Assert
        mockMvc.perform(get(
                        BASE_URL + "/{teamId}",
                        tournament.getId(),
                        team.getTeamId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teamId")
                        .value(team.getTeamId()))
                .andExpect(jsonPath("$.tournamentId")
                        .value(tournament.getId()))
                .andExpect(jsonPath("$.teamName")
                        .value(team.getTeamName()));
    }


    @Test
    void shouldWithdrawTeam() throws Exception {
        // Arrange
        TeamDomain team = createTestTeam(5);
        TournamentDomain tournament = createTestTournament();

        registerTeam(tournament, team, team.getTeamCaptain())
                .andExpect(status().isCreated());

        flushAndClear();

        // Act
        mockMvc.perform(delete(
                        BASE_URL + "/{teamId}",
                        tournament.getId(),
                        team.getTeamId())
                        .with(authenticatedAs(team.getTeamCaptain()))
                        .with(csrf().asHeader()))
                .andExpect(status().isNoContent());

        // Assert
        flushAndClear();

        assertFalse(
                tournamentTeamRepository.existsByTournament_IdAndTeam_Id(
                        tournament.getId(),
                        team.getTeamId())
        );

        // Verify that the team itself still exists
        assertTrue(
                teamRepository.findById(team.getTeamId()).isPresent()
        );
    }


    @Test
    void shouldRejectDuplicateRegistration() throws Exception {
        // Arrange
        TeamDomain team = createTestTeam(5);
        TournamentDomain tournament = createTestTournament();

        // Ensure reversed ID parameters cannot accidentally pass
        if (tournament.getId().equals(team.getTeamId())) {
            tournament = createTestTournament();
        }

        registerTeam(tournament, team, team.getTeamCaptain())
                .andExpect(status().isCreated());

        flushAndClear();

        // Act + Assert
        registerTeam(tournament, team, team.getTeamCaptain())
                .andExpect(status().isConflict())
                .andExpect(result -> assertInstanceOf(
                        TeamInTournamentException.class,
                        result.getResolvedException()
                ));

        assertEquals(
                1L,
                tournamentTeamRepository.countByTournament_Id(
                        tournament.getId())
        );
    }


    @Test
    void shouldRejectUnauthenticatedRegistration() throws Exception {
        // Arrange
        TeamDomain team = createTestTeam(5);
        TournamentDomain tournament = createTestTournament();

        // Act
        mockMvc.perform(post(BASE_URL, tournament.getId())
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(team)))
                .andExpect(status().isForbidden());

        // Assert
        assertFalse(
                tournamentTeamRepository.existsByTournament_IdAndTeam_Id(
                        tournament.getId(),
                        team.getTeamId())
        );
    }


    @Test
    void shouldRejectRegistrationByNonCaptain() throws Exception {
        // Arrange
        TeamDomain team = createTestTeam(5);
        TournamentDomain tournament = createTestTournament();

        UserDomain otherUser = createTestUser(Roles.User);

        // Act
        registerTeam(tournament, team, otherUser)
                .andExpect(status().isForbidden())
                .andExpect(result -> assertInstanceOf(
                        UserNotCaptainException.class,
                        result.getResolvedException()
                ));

        // Assert
        assertFalse(
                tournamentTeamRepository.existsByTournament_IdAndTeam_Id(
                        tournament.getId(),
                        team.getTeamId())
        );
    }


    @Test
    void shouldRejectWithdrawalByNonCaptain() throws Exception {
        // Arrange
        TeamDomain team = createTestTeam(5);
        TournamentDomain tournament = createTestTournament();

        UserDomain otherUser = createTestUser(Roles.User);

        registerTeam(tournament, team, team.getTeamCaptain())
                .andExpect(status().isCreated());

        flushAndClear();

        // Act
        mockMvc.perform(delete(
                        BASE_URL + "/{teamId}",
                        tournament.getId(),
                        team.getTeamId())
                        .with(authenticatedAs(otherUser))
                        .with(csrf().asHeader()))
                .andExpect(status().isForbidden())
                .andExpect(result -> assertInstanceOf(
                        UserNotCaptainException.class,
                        result.getResolvedException()
                ));

        // Assert
        assertTrue(
                tournamentTeamRepository.existsByTournament_IdAndTeam_Id(
                        tournament.getId(),
                        team.getTeamId())
        );
    }


    @Test
    void shouldRejectTeamWithInsufficientMembers() throws Exception {
        // Arrange
        TeamDomain team = createTestTeam(4);
        TournamentDomain tournament = createTestTournament();

        // Act
        registerTeam(tournament, team, team.getTeamCaptain())
                .andExpect(status().isConflict());

        // Assert
        assertFalse(
                tournamentTeamRepository.existsByTournament_IdAndTeam_Id(
                        tournament.getId(),
                        team.getTeamId())
        );
    }


    @Test
    void shouldRejectRegistrationForFullTournament() throws Exception {
        // Arrange
        TournamentDomain tournament =
                createTestTournament(2, TournamentStatus.Open);

        TeamDomain firstTeam = createTestTeam(5);
        TeamDomain secondTeam = createTestTeam(5);
        TeamDomain thirdTeam = createTestTeam(5);

        registerTeam(tournament, firstTeam, firstTeam.getTeamCaptain())
                .andExpect(status().isCreated());

        registerTeam(tournament, secondTeam, secondTeam.getTeamCaptain())
                .andExpect(status().isCreated());

        flushAndClear();

        // Act
         registerTeam(tournament, thirdTeam, thirdTeam.getTeamCaptain())
                .andExpect(status().isConflict());

        // Assert
        assertEquals(
                2L,
                tournamentTeamRepository.countByTournament_Id(
                        tournament.getId())
        );

        assertFalse(
                tournamentTeamRepository.existsByTournament_IdAndTeam_Id(
                        tournament.getId(),
                        thirdTeam.getTeamId())
        );
    }


    @Test
    void shouldRejectRegistrationForClosedTournament() throws Exception {
        // Arrange
        TeamDomain team = createTestTeam(5);

        TournamentDomain tournament =
                createTestTournament(8, TournamentStatus.Closed);

        // Act
        registerTeam(tournament, team, team.getTeamCaptain())
                .andExpect(status().isConflict());

        // Assert
        assertFalse(
                tournamentTeamRepository.existsByTournament_IdAndTeam_Id(
                        tournament.getId(),
                        team.getTeamId())
        );
    }


    @Test
    void shouldReturnEmptyListWhenNoTeamsRegistered() throws Exception {
        // Arrange
        TournamentDomain tournament = createTestTournament();

        // Act + Assert
        mockMvc.perform(get(BASE_URL, tournament.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }


    @Test
    void shouldReturnNotFoundWhenTeamIsNotRegistered() throws Exception {
        // Arrange
        TeamDomain team = createTestTeam(5);
        TournamentDomain tournament = createTestTournament();

        // Act + Assert
        mockMvc.perform(get(
                        BASE_URL + "/{teamId}",
                        tournament.getId(),
                        team.getTeamId()))
                .andExpect(status().isNotFound());
    }



    private UserDomain createTestUser(Roles role) {

        String suffix = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        UserDomain user = new UserDomain(
                null,
                "test" + suffix,
                "test" + suffix + "@test.com",
                "password",
                role
        );

        return userRepository.save(user);
    }


    private TeamDomain createTestTeam(int memberCount) {

        UserDomain captain = createTestUser(Roles.User);

        String teamName = "Test Team " + UUID.randomUUID()
                .toString()
                .substring(0, 8);

        teamService.createTeam(
                new CreateTeamRequestDTO(teamName),
                captain.getId()
        );

        flushAndClear();

        TeamDomain team = teamRepository
                .findByTeamCaptain_Id(captain.getId())
                .orElseThrow();

        for (int i = 1; i < memberCount; i++) {

            UserDomain member = createTestUser(Roles.User);

            teamService.joinTeam(
                    new JoinTeamRequestDTO(team.getInviteCode()),
                    member.getId()
            );
        }

        flushAndClear();

        TeamDomain savedTeam = teamRepository
                .findById(team.getTeamId())
                .orElseThrow();

        assertEquals(
                memberCount,
                savedTeam.getTeamMembers().size()
        );

        return savedTeam;
    }


    private TournamentDomain createTestTournament() {
        return createTestTournament(8, TournamentStatus.Open);
    }


    private TournamentDomain createTestTournament(
            int maxCapacity,
            TournamentStatus tournamentStatus) {

        UserDomain organiser = createTestUser(Roles.Organiser);

        TournamentDomain tournament = new TournamentDomain(
                null,
                "Test Tournament " + UUID.randomUUID()
                        .toString()
                        .substring(0, 8),
                organiser,
                null,
                maxCapacity,
                LocalDateTime.now().plusDays(7),
                LocalDateTime.now().plusDays(14),
                24,
                tournamentStatus
        );

        return tournamentRepository.save(tournament);
    }


    private ResultActions registerTeam(
            TournamentDomain tournament,
            TeamDomain team,
            UserDomain user) throws Exception {

        return mockMvc.perform(post(BASE_URL, tournament.getId())
                .with(authenticatedAs(user))
                .with(csrf().asHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content(registrationJson(team)));
    }


    private String registrationJson(TeamDomain team) {
        return """
                {
                    "teamId": %d
                }
                """.formatted(team.getTeamId());
    }


    private RequestPostProcessor authenticatedAs(UserDomain user) {
        return jwt()
                .jwt(token -> token.subject(user.getId().toString()))
                .authorities(new SimpleGrantedAuthority(
                        "ROLE_" + user.getRole().name()
                ));
    }


    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}