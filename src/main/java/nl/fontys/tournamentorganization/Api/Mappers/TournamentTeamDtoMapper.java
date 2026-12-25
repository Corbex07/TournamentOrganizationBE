package nl.fontys.tournamentorganization.Api.Mappers;

import nl.fontys.tournamentorganization.Api.DTOs.TournamentTeam.TournamentTeamResponseDTO;
import nl.fontys.tournamentorganization.bll.Domains.TournamentTeamDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TournamentTeamDtoMapper {

    @Mapping(source = "tournament.id", target = "tournamentId")
    @Mapping(source = "team.teamId", target = "teamId")
    @Mapping(source = "team.teamName", target = "teamName")
    TournamentTeamResponseDTO toResponseDTO(TournamentTeamDomain domain);
}
