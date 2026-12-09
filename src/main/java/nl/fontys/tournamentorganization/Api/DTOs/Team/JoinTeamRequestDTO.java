package nl.fontys.tournamentorganization.Api.DTOs.Team;

import jakarta.validation.constraints.NotBlank;

public record JoinTeamRequestDTO(

        @NotBlank
        String inviteCode
) {
}
