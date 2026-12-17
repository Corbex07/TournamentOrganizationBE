package nl.fontys.tournamentorganization.dal.Mappers;

import nl.fontys.tournamentorganization.bll.Domains.TournamentTeamDomain;
import nl.fontys.tournamentorganization.dal.Entities.TournamentTeam;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TournamentTeamMapper {

    TournamentTeam toEntity(TournamentTeamDomain tournamentTeamDomain);

    TournamentTeamDomain toDomain(TournamentTeam tournamentTeam);
}
