package nl.fontys.tournamentorganization.Api.DTOs.Team;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record JoinTeamRequestDTO(

        @NotBlank
        String inviteCode
) {
}
