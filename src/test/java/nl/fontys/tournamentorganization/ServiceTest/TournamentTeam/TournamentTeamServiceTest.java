package nl.fontys.tournamentorganization.ServiceTest.TournamentTeam;

import nl.fontys.tournamentorganization.Api.DTOs.TournamentTeam.TournamentTeamRegisterRequestDTO;
import nl.fontys.tournamentorganization.Api.DTOs.TournamentTeam.TournamentTeamResponseDTO;
import nl.fontys.tournamentorganization.Api.Exceptions.*;
import nl.fontys.tournamentorganization.Api.Mappers.TournamentTeamDtoMapper;
import nl.fontys.tournamentorganization.bll.Domains.TeamDomain;
import nl.fontys.tournamentorganization.bll.Domains.TournamentDomain;
import nl.fontys.tournamentorganization.bll.Domains.TournamentTeamDomain;
import nl.fontys.tournamentorganization.bll.enums.TournamentStatus;
import nl.fontys.tournamentorganization.bll.services.TournamentTeamService;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.TeamRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.TournamentRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.TournamentTeamRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class TournamentTeamServiceTest {

    @Mock
    private TournamentTeamRepository tournamentTeamRepository;

    @Mock
    private TournamentRepository tournamentRepository;

    @Mock
    private TeamRepository teamRepository;

    @Mock
    private TournamentTeamDtoMapper tournamentTeamDtoMapper;

    @InjectMocks
    private TournamentTeamService tournamentTeamService;

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private TeamDomain teamDomain;

    @Mock
    private TournamentDomain tournamentDomain;

    @Mock
    private TournamentTeamDomain registration;

    private static final Long TOURNAMENT_ID = 1L;
    private static final Long TEAM_ID = 2L;
    private static final Long CAPTAIN_ID = 3L;
    private static final Long OTHER_USER_ID = 4L;
    private static final Long REGISTRATION_ID = 5L;

    private static final int MAX_CAPACITY = 8;

    private final TournamentTeamRegisterRequestDTO requestDTO =
            new TournamentTeamRegisterRequestDTO(TEAM_ID);

    private final TournamentTeamResponseDTO responseDTO =
            new TournamentTeamResponseDTO(
                    REGISTRATION_ID,
                    TOURNAMENT_ID,
                    TEAM_ID,
                    "Test Team",
                    LocalDateTime.of(2026, 1, 1, 12, 0)
            );

    @Test
    void registerTeam_WithValidTeam_ShouldRegisterTeam() {
        // Arrange
        givenTeamOwnedByCaptain();
        givenOpenTournament();
        givenRegisteredTeamCount(7);
        givenTeamSize(5);

        when(tournamentTeamRepository.save(any(TournamentTeamDomain.class)))
                .thenReturn(registration);

        when(tournamentTeamDtoMapper.toResponseDTO(registration))
                .thenReturn(responseDTO);

        // Act
        TournamentTeamResponseDTO result = tournamentTeamService.registerTeam(
                requestDTO, TOURNAMENT_ID, CAPTAIN_ID);

        // Assert
        assertEquals(responseDTO, result);

        verify(tournamentTeamRepository)
                .save(any(TournamentTeamDomain.class));

        verify(tournamentTeamDtoMapper)
                .toResponseDTO(registration);
    }

    @Test
    void registerTeam_WhenAlreadyRegistered_ShouldThrowException() {
        // Arrange
        givenTeamOwnedByCaptain();
        givenOpenTournament();

        when(tournamentTeamRepository.existsByTournament_IdAndTeam_Id(
                TEAM_ID, TOURNAMENT_ID))
                .thenReturn(true);

        // Act & Assert
        assertThrows(
                TeamInTournamentException.class,
                () -> tournamentTeamService.registerTeam(
                        requestDTO, TOURNAMENT_ID, CAPTAIN_ID)
        );

        verify(tournamentTeamRepository, never()).save(any());
    }

    @Test
    void registerTeam_WhenUserIsNotCaptain_ShouldThrowException() {
        // Arrange
        givenTeamOwnedByCaptain();

        // Act & Assert
        assertThrows(
                UserNotCaptainException.class,
                () -> tournamentTeamService.registerTeam(
                        requestDTO, TOURNAMENT_ID, OTHER_USER_ID)
        );

        verify(tournamentTeamRepository, never()).save(any());
    }

    @Test
    void registerTeam_WhenTournamentIsClosed_ShouldThrowException() {
        // Arrange
        givenTeamOwnedByCaptain();

        when(tournamentRepository.findById(TOURNAMENT_ID))
                .thenReturn(Optional.of(tournamentDomain));

        givenClosedTournament();

        // Act & Assert
        assertThrows(
                TournamentNotOpenException.class,
                () -> tournamentTeamService.registerTeam(
                        requestDTO, TOURNAMENT_ID, CAPTAIN_ID)
        );

        verify(tournamentTeamRepository, never()).save(any());
    }

    @Test
    void registerTeam_WhenTournamentIsFull_ShouldThrowException() {
        // Arrange
        givenTeamOwnedByCaptain();
        givenOpenTournament();
        givenRegisteredTeamCount(MAX_CAPACITY);

        // Act & Assert
        assertThrows(
                TournamentFullException.class,
                () -> tournamentTeamService.registerTeam(
                        requestDTO, TOURNAMENT_ID, CAPTAIN_ID)
        );

        verify(tournamentTeamRepository, never()).save(any());
    }

    @Test
    void registerTeam_WhenTeamHasInsufficientMembers_ShouldThrowException() {
        // Arrange
        givenTeamOwnedByCaptain();
        givenOpenTournament();
        givenRegisteredTeamCount(0);
        givenTeamSize(4);

        // Act & Assert
        assertThrows(
                InsufficientTeamMembersException.class,
                () -> tournamentTeamService.registerTeam(
                        requestDTO, TOURNAMENT_ID, CAPTAIN_ID)
        );

        verify(tournamentTeamRepository, never()).save(any());
    }

    @Test
    void registerTeam_WhenTournamentDoesNotExist_ShouldThrowException() {
        // Arrange
        givenTeamOwnedByCaptain();

        when(tournamentRepository.findById(TOURNAMENT_ID))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                TournamentNotFoundException.class,
                () -> tournamentTeamService.registerTeam(
                        requestDTO, TOURNAMENT_ID, CAPTAIN_ID)
        );

        verify(tournamentTeamRepository, never()).save(any());
    }

    @Test
    void getTeams_WhenTournamentExists_ShouldReturnRegisteredTeams() {
        // Arrange
        when(tournamentRepository.existsById(TOURNAMENT_ID))
                .thenReturn(true);

        when(tournamentTeamRepository.findAllByTournament_Id(TOURNAMENT_ID))
                .thenReturn(List.of(registration));

        when(tournamentTeamDtoMapper.toResponseDTO(registration))
                .thenReturn(responseDTO);

        // Act
        List<TournamentTeamResponseDTO> result =
                tournamentTeamService.getTeams(TOURNAMENT_ID);

        // Assert
        assertEquals(1, result.size());
        assertEquals(responseDTO, result.get(0));
    }

    @Test
    void getTeam_WhenRegistrationExists_ShouldReturnRegistration() {
        // Arrange
        when(tournamentTeamRepository.findByTournament_IdAndTeam_Id(
                TOURNAMENT_ID, TEAM_ID))
                .thenReturn(Optional.of(registration));

        when(tournamentTeamDtoMapper.toResponseDTO(registration))
                .thenReturn(responseDTO);

        // Act
        TournamentTeamResponseDTO result =
                tournamentTeamService.getTeam(TOURNAMENT_ID, TEAM_ID);

        // Assert
        assertEquals(responseDTO, result);
    }

    @Test
    void withdrawTeam_WhenUserIsCaptain_ShouldDeleteRegistration() {
        // Arrange
        givenRegistrationWithCaptain();

        when(registration.getTournament())
                .thenReturn(tournamentDomain);

        when(tournamentDomain.getTournamentStatus())
                .thenReturn(TournamentStatus.Open);

        when(registration.getId())
                .thenReturn(REGISTRATION_ID);

        // Act
        tournamentTeamService.withdrawTeam(
                TOURNAMENT_ID, TEAM_ID, CAPTAIN_ID);

        // Assert
        verify(tournamentTeamRepository)
                .deleteById(REGISTRATION_ID);
    }

    @Test
    void withdrawTeam_WhenUserIsNotCaptain_ShouldThrowException() {
        // Arrange
        givenRegistrationWithCaptain();

        // Act & Assert
        assertThrows(
                UserNotCaptainException.class,
                () -> tournamentTeamService.withdrawTeam(
                        TOURNAMENT_ID, TEAM_ID, OTHER_USER_ID)
        );

        verify(tournamentTeamRepository, never()).deleteById(anyLong());
    }

    @Test
    void withdrawTeam_WhenTournamentIsClosed_ShouldThrowException() {
        // Arrange
        givenRegistrationWithCaptain();

        when(registration.getTournament())
                .thenReturn(tournamentDomain);

        givenClosedTournament();

        // Act & Assert
        assertThrows(
                TournamentNotOpenException.class,
                () -> tournamentTeamService.withdrawTeam(
                        TOURNAMENT_ID, TEAM_ID, CAPTAIN_ID)
        );

        verify(tournamentTeamRepository, never()).deleteById(anyLong());
    }

    @Test
    void registerTeam_WhenTeamDoesNotExist_ShouldThrowException() {
        when(teamRepository.findById(TEAM_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                TeamNotFoundException.class,
                () -> tournamentTeamService.registerTeam(
                        requestDTO, TOURNAMENT_ID, CAPTAIN_ID)
        );

        verify(tournamentTeamRepository, never()).save(any());
    }

    @Test
    void getTeams_WhenNoTeamsAreRegistered_ShouldReturnEmptyList() {
        when(tournamentRepository.existsById(TOURNAMENT_ID))
                .thenReturn(true);

        when(tournamentTeamRepository.findAllByTournament_Id(TOURNAMENT_ID))
                .thenReturn(List.of());

        List<TournamentTeamResponseDTO> result =
                tournamentTeamService.getTeams(TOURNAMENT_ID);

        assertTrue(result.isEmpty());
    }

    @Test
    void getTeams_WhenTournamentDoesNotExist_ShouldThrowException() {
        when(tournamentRepository.existsById(TOURNAMENT_ID))
                .thenReturn(false);

        assertThrows(
                TournamentNotFoundException.class,
                () -> tournamentTeamService.getTeams(TOURNAMENT_ID)
        );
    }

    @Test
    void withdrawTeam_WhenRegistrationDoesNotExist_ShouldThrowException() {
        when(tournamentTeamRepository.findByTournament_IdAndTeam_Id(
                TOURNAMENT_ID, TEAM_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                TournamentTeamNotFoundException.class,
                () -> tournamentTeamService.withdrawTeam(
                        TOURNAMENT_ID, TEAM_ID, CAPTAIN_ID)
        );

        verify(tournamentTeamRepository, never()).deleteById(anyLong());
    }

    @Test
    void getTeam_WhenRegistrationDoesNotExist_ShouldThrowException() {
        when(tournamentTeamRepository.findByTournament_IdAndTeam_Id(
                TOURNAMENT_ID, TEAM_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                TournamentTeamNotFoundException.class,
                () -> tournamentTeamService.getTeam(
                        TOURNAMENT_ID, TEAM_ID)
        );
    }


    private void givenTeamOwnedByCaptain() {
        when(teamRepository.findById(TEAM_ID))
                .thenReturn(Optional.of(teamDomain));

        when(teamDomain.getTeamCaptain().getId())
                .thenReturn(CAPTAIN_ID);
    }

    private void givenOpenTournament() {
        when(tournamentRepository.findById(TOURNAMENT_ID))
                .thenReturn(Optional.of(tournamentDomain));

        when(tournamentDomain.getTournamentStatus())
                .thenReturn(TournamentStatus.Open);
    }

    private void givenClosedTournament() {
        when(tournamentDomain.getTournamentStatus())
                .thenReturn(TournamentStatus.Closed);

        when(tournamentDomain.getId())
                .thenReturn(TOURNAMENT_ID);
    }

    private void givenRegisteredTeamCount(long count) {
        when(tournamentDomain.getId())
                .thenReturn(TOURNAMENT_ID);

        when(tournamentDomain.getMaxCapacity())
                .thenReturn(MAX_CAPACITY);

        when(tournamentTeamRepository.countByTournament_Id(TOURNAMENT_ID))
                .thenReturn(count);
    }

    private void givenTeamSize(int size) {
        when(teamDomain.getTeamMembers().size())
                .thenReturn(size);
    }

    private void givenRegistrationWithCaptain() {
        when(tournamentTeamRepository.findByTournament_IdAndTeam_Id(
                TOURNAMENT_ID, TEAM_ID))
                .thenReturn(Optional.of(registration));

        when(registration.getTeam())
                .thenReturn(teamDomain);

        when(teamDomain.getTeamCaptain().getId())
                .thenReturn(CAPTAIN_ID);
    }
}