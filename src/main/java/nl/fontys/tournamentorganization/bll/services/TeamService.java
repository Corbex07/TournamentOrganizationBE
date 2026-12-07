package nl.fontys.tournamentorganization.bll.services;

import jakarta.transaction.Transactional;
import nl.fontys.tournamentorganization.Api.DTOs.Team.CreateTeamRequestDTO;
import nl.fontys.tournamentorganization.Api.DTOs.Team.JoinTeamRequestDTO;
import nl.fontys.tournamentorganization.Api.DTOs.Team.TeamResponseDTO;
import nl.fontys.tournamentorganization.Api.DTOs.Tournament.CreateTournamentRequestDTO;
import nl.fontys.tournamentorganization.Api.Exceptions.TeamFullException;
import nl.fontys.tournamentorganization.Api.Exceptions.TeamNotFoundException;
import nl.fontys.tournamentorganization.Api.Exceptions.UserAlreadyInTeamException;
import nl.fontys.tournamentorganization.Api.Exceptions.UserNotFoundException;
import nl.fontys.tournamentorganization.Api.Mappers.TeamDtoMapper;
import nl.fontys.tournamentorganization.Api.Mappers.UserDtoMapper;
import nl.fontys.tournamentorganization.bll.Domains.TeamDomain;
import nl.fontys.tournamentorganization.bll.Domains.TournamentDomain;
import nl.fontys.tournamentorganization.bll.Domains.UserDomain;
import nl.fontys.tournamentorganization.bll.enums.TeamStatus;
import nl.fontys.tournamentorganization.bll.enums.TournamentStatus;
import nl.fontys.tournamentorganization.dal.Entities.Users;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.TeamRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.UserRepository;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class TeamService {

    private static final Integer MAX_TEAM_SIZE = 7;

    private final UserRepository userRepository;

    private final TeamDtoMapper teamDtoMapper;

    private final TeamRepository teamRepository;

    private final SecureRandom random = new SecureRandom();

    private static final String CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    public TeamService(UserRepository userRepository, TeamDtoMapper teamDtoMapper, TeamRepository teamRepository) {
        this.userRepository = userRepository;
        this.teamDtoMapper = teamDtoMapper;
        this.teamRepository = teamRepository;
    }

    @Transactional
    public void createTeam(CreateTeamRequestDTO dto, Long captainId) {

        UserDomain captain = userRepository.findById(captainId)
                .orElseThrow(() ->
                        new UserNotFoundException(captainId)
                );

        if (captain.getTeamId() != null) {
            throw new UserAlreadyInTeamException(captainId);
        }

        TeamDomain teamDomain = teamDtoMapper.toTeamDomain(dto);

        teamDomain.setTeamCaptain(captain);

        String inviteCode = generateUniqueInviteCode();

        teamDomain.setInviteCode(inviteCode);

        teamDomain.getTeamMembers().add(captain);

        TeamDomain savedTeam = teamRepository.save(teamDomain);

        captain.setTeamId(savedTeam.getTeamId());
        userRepository.save(captain);
    }

    @Transactional
    public void joinTeam(JoinTeamRequestDTO dto, Long userId) {

        UserDomain user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException(userId)
                );

        TeamDomain team = teamRepository
                .findTeamByInviteCode(dto.inviteCode())
                .orElseThrow(() ->
                        new TeamNotFoundException(dto.inviteCode())
                );

        if (user.getTeamId() != null) {
            throw new UserAlreadyInTeamException(userId);
        }

        if (isFull(team)) {
            throw new TeamFullException();
        }

        teamRepository.addMember(team.getInviteCode(), userId);
    }

    public TeamResponseDTO getMyTeam(Long id)
    {
        UserDomain userDomain = userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException(id)
                );

        if (userDomain.getTeamId() == null) {
            return null;
        }

        TeamDomain teamDomain = teamRepository.findById(userDomain.getTeamId())
                .orElseThrow(TeamNotFoundException::new);
        return teamDtoMapper.toResponseDTO(teamDomain);


    }

    private String generateInviteCode() {
        StringBuilder code = new StringBuilder();

        for (int i = 0; i < 10; i++) {
            int index = random.nextInt(CHARACTERS.length());
            code.append(CHARACTERS.charAt(index));
        }

        return code.toString();
    }

    private String generateUniqueInviteCode() {
        String code;

        do {
            code = generateInviteCode();
        } while (teamRepository.existsByInviteCode(code));

        return code;
    }

    @Transactional
    public void leaveTeam(String userId) {

        Long id = Long.parseLong(userId);

        UserDomain user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        if (user.getTeamId() == null) {
            throw new IllegalStateException("User is not in a team");
        }

        TeamDomain teamDomain = teamRepository.findById(user.getTeamId())
                .orElseThrow(TeamNotFoundException::new);

        if (Objects.equals(teamDomain.getTeamCaptain().getId(), id)) {
            disbandTeam(teamDomain);
            return;
        }

        teamDomain.getTeamMembers()
                .removeIf(member -> Objects.equals(member.getId(), id));

        user.setTeamId(null);

        userRepository.save(user);
        teamRepository.save(teamDomain);
    }

    private void disbandTeam(TeamDomain teamDomain) {

        for (UserDomain member : teamDomain.getTeamMembers()) {
            member.setTeamId(null);
            userRepository.save(member);
        }

        teamDomain.getTeamMembers().clear();

        teamDomain.setStatus(TeamStatus.Disbanded);
        teamDomain.setDisbandedAt(LocalDateTime.now());

        teamRepository.save(teamDomain);
    }

    private boolean isFull(TeamDomain teamDomain) {
        return teamDomain.getTeamMembers().size() >= MAX_TEAM_SIZE;
    }
}





