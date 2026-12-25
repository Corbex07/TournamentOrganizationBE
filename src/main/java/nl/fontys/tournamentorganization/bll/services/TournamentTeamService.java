package nl.fontys.tournamentorganization.bll.services;

import jakarta.transaction.Transactional;
import nl.fontys.tournamentorganization.Api.DTOs.TournamentTeam.TournamentTeamRegisterRequestDTO;
import nl.fontys.tournamentorganization.Api.DTOs.TournamentTeam.TournamentTeamResponseDTO;
import nl.fontys.tournamentorganization.Api.Exceptions.*;
import nl.fontys.tournamentorganization.Api.Mappers.TournamentTeamDtoMapper;
import nl.fontys.tournamentorganization.bll.Domains.TeamDomain;
import nl.fontys.tournamentorganization.bll.Domains.TournamentDomain;
import nl.fontys.tournamentorganization.bll.Domains.TournamentTeamDomain;
import nl.fontys.tournamentorganization.bll.enums.TournamentStatus;
import nl.fontys.tournamentorganization.dal.Entities.Tournament;
import nl.fontys.tournamentorganization.dal.Entities.TournamentTeam;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.TeamRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.TournamentRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.TournamentTeamRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TournamentTeamService {

    public final TournamentTeamRepository tournamentTeamRepository;

    public final TournamentRepository tournamentRepository;

    public final TeamRepository teamRepository;

    private final TournamentTeamDtoMapper tournamentTeamDtoMapper;

    private static final int MINIMUM_TEAM_SIZE = 5;

    public TournamentTeamService(TournamentTeamRepository tournamentTeamRepository, TournamentRepository tournamentRepository, TeamRepository teamRepository, TournamentTeamDtoMapper tournamentTeamDtoMapper) {
        this.tournamentTeamRepository = tournamentTeamRepository;
        this.tournamentRepository = tournamentRepository;
        this.teamRepository = teamRepository;
        this.tournamentTeamDtoMapper = tournamentTeamDtoMapper;
    }

    @Transactional
    public TournamentTeamResponseDTO registerTeam(
            TournamentTeamRegisterRequestDTO requestDTO,
            Long tournamentId,
            Long userId) {

            TeamDomain teamDomain = teamRepository.findById(requestDTO.teamId())
                    .orElseThrow(TeamNotFoundException::new);

            validateCaptain(teamDomain, userId);

            TournamentDomain tournamentDomain = tournamentRepository.findById(tournamentId)
                    .orElseThrow(() -> new TournamentNotFoundException(tournamentId));

            validateTournamentOpen(tournamentDomain);
            validateDuplicateRegistration(requestDTO.teamId(), tournamentId);
            validateCapacity(tournamentDomain);
            validateTeamSize(teamDomain);

            TournamentTeamDomain tournamentTeamDomain = new TournamentTeamDomain(
                    teamDomain, tournamentDomain, LocalDateTime.now()
            );

            TournamentTeamDomain saved = tournamentTeamRepository.save(tournamentTeamDomain);

            return new TournamentTeamResponseDTO(
                    saved.getId(),
                    tournamentId,
                    requestDTO.teamId(),
                    teamDomain.getTeamName(),
                    saved.getRegisteredAt()
            );
        }

    @Transactional
    public List<TournamentTeamResponseDTO> getTeams(Long tournamentId) {

        if (!tournamentRepository.existsById(tournamentId)) {
            throw new TournamentNotFoundException(tournamentId);
        }

        return tournamentTeamRepository.findAllByTournament_Id(tournamentId)
                .stream()
                .map(tournamentTeamDtoMapper::toResponseDTO)
                .toList();
    }

    @Transactional
    public TournamentTeamResponseDTO getTeam(Long tournamentId, Long teamId) {

        return tournamentTeamRepository
                .findByTournament_IdAndTeam_Id(tournamentId, teamId)
                .map(tournamentTeamDtoMapper::toResponseDTO)
                .orElseThrow(() -> new TournamentTeamNotFoundException(
                        tournamentId, teamId));
    }

    @Transactional
    public void withdrawTeam(Long tournamentId, Long teamId, Long userId) {

        TournamentTeamDomain registration = tournamentTeamRepository
                .findByTournament_IdAndTeam_Id(tournamentId, teamId)
                .orElseThrow(() -> new TournamentTeamNotFoundException(
                        tournamentId, teamId));

        validateCaptain(registration.getTeam(), userId);
        validateTournamentOpen(registration.getTournament());

        tournamentTeamRepository.deleteById(registration.getId());
    }

    private void validateCaptain(TeamDomain teamDomain, Long userId) {
        if (!teamDomain.getTeamCaptain().getId().equals(userId)) {
            throw new UserNotCaptainException(userId);
        }
    }

    private void validateTournamentOpen(TournamentDomain tournamentDomain) {
        if (tournamentDomain.getTournamentStatus() != TournamentStatus.Open) {
            throw new TournamentNotOpenException(tournamentDomain.getId());
        }
    }

    private void validateDuplicateRegistration(Long teamId, Long tournamentId) {
        if (tournamentTeamRepository.existsByTournament_IdAndTeam_Id(teamId, tournamentId)) {
            throw new TeamInTournamentException(teamId, tournamentId);
        }
    }

    private void validateCapacity(TournamentDomain tournamentDomain) {
        long registeredTeams = tournamentTeamRepository
                .countByTournament_Id(tournamentDomain.getId());

        if (registeredTeams >= tournamentDomain.getMaxCapacity()) {
            throw new TournamentFullException(tournamentDomain.getId());
        }
    }

    private void validateTeamSize(TeamDomain teamDomain) {
        if (teamDomain.getTeamMembers().size() < MINIMUM_TEAM_SIZE) {
            throw new InsufficientTeamMembersException(teamDomain.getTeamId());
        }
    }


    }
