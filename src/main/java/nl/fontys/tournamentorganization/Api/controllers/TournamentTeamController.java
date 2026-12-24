package nl.fontys.tournamentorganization.Api.controllers;

import nl.fontys.tournamentorganization.Api.DTOs.TournamentTeam.TournamentTeamResponseDTO;
import nl.fontys.tournamentorganization.bll.services.TournamentTeamService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/V1/tournaments/{tournamentId}/teams")
public class TournamentTeamController {

    private final TournamentTeamService tournamentTeamService;

    public TournamentTeamController(
            TournamentTeamService tournamentTeamService) {
        this.tournamentTeamService = tournamentTeamService;
    }

    @PostMapping
    public ResponseEntity<TournamentTeamResponseDTO> registerTeam(
            @PathVariable Long tournamentId,
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.valueOf(Objects.requireNonNull(jwt.getSubject()));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tournamentTeamService.registerTeam(
                        ));
    }

    @GetMapping
    public ResponseEntity<List<TournamentTeamResponseDTO>> getTeams(
            @PathVariable Long tournamentId) {

        return ResponseEntity.ok(
                tournamentTeamService.getTeams(tournamentId));
    }

    @GetMapping("/{teamId}")
    public ResponseEntity<TournamentTeamResponseDTO> getTeam(
            @PathVariable Long tournamentId,
            @PathVariable Long teamId) {

        return ResponseEntity.ok(
                tournamentTeamService.getTeam(tournamentId, teamId));
    }

    @DeleteMapping("/{teamId}")
    public ResponseEntity<Void> withdrawTeam(
            @PathVariable Long tournamentId,
            @PathVariable Long teamId,
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.valueOf(jwt.getSubject());

        tournamentTeamService.withdrawTeam(
                tournamentId, teamId, userId);

        return ResponseEntity.noContent().build();
    }
}
