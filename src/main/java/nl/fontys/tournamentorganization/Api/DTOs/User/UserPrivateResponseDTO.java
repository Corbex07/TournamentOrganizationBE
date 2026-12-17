package nl.fontys.tournamentorganization.Api.DTOs.User;

import nl.fontys.tournamentorganization.bll.enums.Roles;

public record UserPrivateResponseDTO(
        Long id,
        String username,
        String email,
        Roles role
) { }
