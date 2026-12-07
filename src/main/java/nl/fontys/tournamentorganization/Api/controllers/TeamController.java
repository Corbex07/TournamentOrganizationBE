package nl.fontys.tournamentorganization.Api.controllers;

import jakarta.validation.Valid;
import nl.fontys.tournamentorganization.Api.DTOs.Team.CreateTeamRequestDTO;
import nl.fontys.tournamentorganization.Api.DTOs.Team.JoinTeamRequestDTO;
import nl.fontys.tournamentorganization.Api.DTOs.Team.TeamResponseDTO;
import nl.fontys.tournamentorganization.Api.DTOs.Tournament.CreateTournamentRequestDTO;
import nl.fontys.tournamentorganization.bll.services.TeamService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@RestController
@RequestMapping("api/V1/team")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {

        this.teamService = teamService;
    }

    @PostMapping("/join")
    public ResponseEntity<?> JoinTeam(
            @Valid @RequestBody JoinTeamRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(Objects.requireNonNull(jwt.getSubject()));

        teamService.joinTeam(request, userId);

        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PostMapping
    public ResponseEntity<?> CreateTeam(
            @Valid @RequestBody CreateTeamRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(Objects.requireNonNull(jwt.getSubject()));

        teamService.createTeam(request, userId);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/me")
    public ResponseEntity<TeamResponseDTO> getMyTeam(
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.valueOf(Objects.requireNonNull(jwt.getSubject()));

        TeamResponseDTO team = teamService.getMyTeam(userId);

        if (team == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(team);
    }

    @DeleteMapping("/me/leave")
    public ResponseEntity<TeamResponseDTO> leaveTeam(
            @AuthenticationPrincipal Jwt jwt) {

        teamService.leaveTeam(jwt.getSubject());

        return ResponseEntity.noContent().build();
    }

}
