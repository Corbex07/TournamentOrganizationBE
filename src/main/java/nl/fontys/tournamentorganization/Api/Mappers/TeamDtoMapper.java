package nl.fontys.tournamentorganization.Api.Mappers;

import nl.fontys.tournamentorganization.Api.DTOs.Team.CreateTeamRequestDTO;
import nl.fontys.tournamentorganization.Api.DTOs.Team.TeamResponseDTO;
import nl.fontys.tournamentorganization.bll.Domains.TeamDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TeamDtoMapper {

    @Mapping(target = "teamId", ignore = true)
    @Mapping(target = "teamCaptain", ignore = true)
    @Mapping(target = "inviteCode", ignore = true)
    @Mapping(target = "teamMembers", ignore = true)
    TeamDomain toTeamDomain(CreateTeamRequestDTO requestDTO);

    TeamResponseDTO toResponseDTO(TeamDomain teamDomain);

}
