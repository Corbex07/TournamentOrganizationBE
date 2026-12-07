package nl.fontys.tournamentorganization.Api.DTOs.Team;

import nl.fontys.tournamentorganization.bll.Domains.UserDomain;

import java.util.List;

public record TeamResponseDTO(
        Long teamId,
        String teamName,
        UserDomain teamCaptain,
        String inviteCode,
        List<UserDomain> teamMembers
) {
}
