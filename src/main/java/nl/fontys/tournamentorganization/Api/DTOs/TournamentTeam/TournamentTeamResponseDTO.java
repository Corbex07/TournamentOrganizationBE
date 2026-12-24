package nl.fontys.tournamentorganization.Api.DTOs.TournamentTeam;

public record TournamentTeamResponseDTO(
     Long id,
     Long tournamentId,
     Long teamId,
     String teamName,
     String registeredAt
) { }
