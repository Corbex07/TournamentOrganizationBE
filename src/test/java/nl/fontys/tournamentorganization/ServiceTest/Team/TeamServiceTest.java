package nl.fontys.tournamentorganization.ServiceTest.Team;

import nl.fontys.tournamentorganization.Api.DTOs.Team.CreateTeamRequestDTO;
import nl.fontys.tournamentorganization.Api.DTOs.Team.JoinTeamRequestDTO;
import nl.fontys.tournamentorganization.Api.Exceptions.TeamFullException;
import nl.fontys.tournamentorganization.Api.Exceptions.TeamNotFoundException;
import nl.fontys.tournamentorganization.Api.Exceptions.UserAlreadyInTeamException;
import nl.fontys.tournamentorganization.Api.Exceptions.UserNotFoundException;
import nl.fontys.tournamentorganization.Api.Mappers.TeamDtoMapper;
import nl.fontys.tournamentorganization.bll.Domains.TeamDomain;
import nl.fontys.tournamentorganization.bll.Domains.TournamentDomain;
import nl.fontys.tournamentorganization.bll.Domains.UserDomain;
import nl.fontys.tournamentorganization.bll.services.TeamService;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.TeamRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeamServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TeamRepository teamRepository;

    @Mock
    private TeamDtoMapper teamDtoMapper;

    @InjectMocks
    private TeamService teamService;

    private UserDomain captain;
    private UserDomain user;
    private TeamDomain team;

    @BeforeEach
    void setUp() {
        captain = new UserDomain(
                1L,
                "captain",
                "captain@example.com",
                "passwordHash"
        );

        user = new UserDomain(
                2L,
                "player",
                "player@example.com",
                "passwordHash"
        );

        team = new TeamDomain(
                1L,
                "Test Team",
                captain,
                "ABC123DEFG",
                new ArrayList<>(List.of(captain))
        );
    }

    private CreateTeamRequestDTO createValidCreateTeamRequestDTO() {
        return new CreateTeamRequestDTO(
                "Test Team"
        );
    }

    private JoinTeamRequestDTO createValidJoinTeamRequestDTO() {
        return new JoinTeamRequestDTO(
                "ABC123DEFG"
        );
    }

    private void fillTeamToSize(int size) {
        while (team.getTeamMembers().size() < size) {
            long id = 100L + team.getTeamMembers().size();

            UserDomain member = new UserDomain(
                    id,
                    "player" + id,
                    "player" + id + "@example.com",
                    "passwordHash"
            );

            member.setTeamId(team.getTeamId());

            team.getTeamMembers().add(member);
        }
    }


    @Test
    void createTeam_shouldSuccessfullyCreateTeam_withCorrectInformation() {
        // Arrange
        CreateTeamRequestDTO createTeamRequestDTO =
                createValidCreateTeamRequestDTO();

        TeamDomain mappedTeam = new TeamDomain(
                null,
                "Test Team",
                null,
                null,
                new ArrayList<>()
        );

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(captain));

        when(teamDtoMapper.toTeamDomain(createTeamRequestDTO))
                .thenReturn(mappedTeam);

        when(teamRepository.save(any(TeamDomain.class)))
                .thenAnswer(invocation -> {
                    TeamDomain team = invocation.getArgument(0);
                    team.setTeamId(1L);
                    return team;
                });

        // Act
        teamService.createTeam(createTeamRequestDTO, 1L);

        // Assert
        ArgumentCaptor<TeamDomain> captor =
                ArgumentCaptor.forClass(TeamDomain.class);

        verify(teamRepository).save(captor.capture());

        TeamDomain savedTeam = captor.getValue();

        assertEquals("Test Team", savedTeam.getTeamName());
        assertEquals(captain, savedTeam.getTeamCaptain());
        assertTrue(savedTeam.getTeamMembers().contains(captain));
        assertEquals(1, savedTeam.getTeamMembers().size());

        assertNotNull(savedTeam.getInviteCode());
        assertTrue(savedTeam.getInviteCode().matches("[A-Z0-9]{10}"));
    }

    @Test
    void createTeam_shouldThrowException_whenCaptainDoesNotExist() {
        // Arrange
        CreateTeamRequestDTO createTeamRequestDTO =
                createValidCreateTeamRequestDTO();

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        // Assert + Act

        assertThrows(
                UserNotFoundException.class,
                () -> teamService.createTeam(createTeamRequestDTO, 1L)
        );

        verify(teamRepository, never())
                .save(any(TeamDomain.class));

    }

    @Test
    void createTeam_shouldThrowException_whenCaptainAlreadyInTeam() {
        // Arrange
        CreateTeamRequestDTO createTeamRequestDTO =
                createValidCreateTeamRequestDTO();

        captain.setTeamId(team.getTeamId());

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(captain));

        // Assert + Act

        assertThrows(
                UserAlreadyInTeamException.class,
                () -> teamService.createTeam(createTeamRequestDTO, 1L)
        );

        verify(teamRepository, never())
                .save(any(TeamDomain.class));

    }

    @Test
    void createTeam_whenInviteCodeAlreadyExists_shouldRegenerateCode() {
        // Arrange
        CreateTeamRequestDTO dto = createValidCreateTeamRequestDTO();

        TeamDomain mappedTeam = new TeamDomain(
                null,
                "Test Team",
                null,
                null,
                new ArrayList<>()
        );

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(captain));

        when(teamDtoMapper.toTeamDomain(dto))
                .thenReturn(mappedTeam);

        when(teamRepository.existsByInviteCode(anyString()))
                .thenReturn(true, false);

        when(teamRepository.save(any(TeamDomain.class)))
                .thenAnswer(invocation -> {
                    TeamDomain team = invocation.getArgument(0);
                    team.setTeamId(1L);
                    return team;
                });

        // Act
        teamService.createTeam(dto, 1L);

        // Assert
        ArgumentCaptor<String> codeCaptor =
                ArgumentCaptor.forClass(String.class);

        verify(teamRepository, times(2))
                .existsByInviteCode(codeCaptor.capture());

        List<String> generatedCodes = codeCaptor.getAllValues();

        ArgumentCaptor<TeamDomain> teamCaptor =
                ArgumentCaptor.forClass(TeamDomain.class);

        verify(teamRepository).save(teamCaptor.capture());

        assertEquals(
                generatedCodes.get(1),
                teamCaptor.getValue().getInviteCode()
        );
    }

    // ------------------------------------------------------------------------------------------------------------------

    @Test
    void joinTeam_shouldSuccessfullyJoinTeam_withCorrectInformation() {
        // Arrange
        JoinTeamRequestDTO joinTeamRequestDTO = createValidJoinTeamRequestDTO();

        when(userRepository.findById(user.getId()))
                .thenReturn(Optional.of(user));

        when(teamRepository.findTeamByInviteCode(
                joinTeamRequestDTO.inviteCode()))
                .thenReturn(Optional.of(team));

        // Act
        teamService.joinTeam(joinTeamRequestDTO, user.getId());

        // Assert
        verify(teamRepository).addMember(
                team.getInviteCode(),
                user.getId()
        );
    }
    @Test
    void joinTeam_whenUserDoesNotExist_shouldThrowException() {
        // Arrange
        JoinTeamRequestDTO dto = createValidJoinTeamRequestDTO();

        when(userRepository.findById(user.getId()))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                UserNotFoundException.class,
                () -> teamService.joinTeam(dto, user.getId())
        );

        verifyNoInteractions(teamRepository);
    }

    @Test
    void joinTeam_whenInviteCodeIsInvalid_shouldThrowException() {
        // Arrange
        JoinTeamRequestDTO dto = new JoinTeamRequestDTO("INVALID123");

        when(userRepository.findById(user.getId()))
                .thenReturn(Optional.of(user));

        when(teamRepository.findTeamByInviteCode(dto.inviteCode()))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                TeamNotFoundException.class,
                () -> teamService.joinTeam(dto, user.getId())
        );

        verify(teamRepository, never())
                .addMember(anyString(), anyLong());
    }

    @Test
    void joinTeam_whenUserAlreadyInRequestedTeam_shouldThrowException() {
        // Arrange
        JoinTeamRequestDTO dto = createValidJoinTeamRequestDTO();
        user.setTeamId(team.getTeamId());
        team.getTeamMembers().add(user);

        when(userRepository.findById(user.getId()))
                .thenReturn(Optional.of(user));

        when(teamRepository.findTeamByInviteCode(dto.inviteCode()))
                .thenReturn(Optional.of(team));

        // Act & Assert
        assertThrows(
                UserAlreadyInTeamException.class,
                () -> teamService.joinTeam(dto, user.getId())
        );

        verify(teamRepository, never())
                .addMember(anyString(), anyLong());
    }

    @Test
    void joinTeam_whenUserAlreadyInAnotherTeam_shouldThrowException() {
        // Arrange
        JoinTeamRequestDTO dto = createValidJoinTeamRequestDTO();

        user.setTeamId(team.getTeamId());

        when(userRepository.findById(user.getId()))
                .thenReturn(Optional.of(user));

        when(teamRepository.findTeamByInviteCode(dto.inviteCode()))
                .thenReturn(Optional.of(team));

        // Act & Assert
        assertThrows(
                UserAlreadyInTeamException.class,
                () -> teamService.joinTeam(dto, user.getId())
        );

        verify(teamRepository, never())
                .addMember(anyString(), anyLong());
    }

    @Test
    void joinTeam_whenTeamIsFull_shouldThrowException() {
        // Arrange
        JoinTeamRequestDTO dto =createValidJoinTeamRequestDTO();

        fillTeamToSize(7);

        when(userRepository.findById(user.getId()))
                .thenReturn(Optional.of(user));

        when(teamRepository.findTeamByInviteCode(dto.inviteCode()))
                .thenReturn(Optional.of(team));

        // Act & Assert
        assertThrows(
                TeamFullException.class,
                () -> teamService.joinTeam(dto, user.getId())
        );

        verify(teamRepository, never())
                .addMember(anyString(), anyLong());
    }

    @Test
    void joinTeam_whenTeamHasOneRemainingSlot_shouldSuccessfullyJoin() {
        // Arrange
        JoinTeamRequestDTO dto = createValidJoinTeamRequestDTO();

        fillTeamToSize(6);

        when(userRepository.findById(user.getId()))
                .thenReturn(Optional.of(user));

        when(teamRepository.findTeamByInviteCode(dto.inviteCode()))
                .thenReturn(Optional.of(team));

        // Act
        teamService.joinTeam(dto, user.getId());

        // Assert
        verify(teamRepository).addMember(
                team.getInviteCode(),
                user.getId()
        );
    }


}