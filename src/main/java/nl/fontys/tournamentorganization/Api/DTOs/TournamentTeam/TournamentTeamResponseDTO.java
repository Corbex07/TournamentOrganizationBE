package nl.fontys.tournamentorganization.Api.DTOs.TournamentTeam;

import java.time.LocalDateTime;

public record TournamentTeamResponseDTO(
     Long id,
     Long tournamentId,
     Long teamId,
     String teamName,
     LocalDateTime registeredAt
) { }
