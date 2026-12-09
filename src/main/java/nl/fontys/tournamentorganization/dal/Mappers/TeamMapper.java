package nl.fontys.tournamentorganization.dal.Mappers;

import nl.fontys.tournamentorganization.bll.Domains.TeamDomain;
import nl.fontys.tournamentorganization.dal.Entities.Team;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring",
        uses = UserMapper.class)
public interface TeamMapper {

    Team toEntity(TeamDomain domain);

    TeamDomain toDomain(Team entity);
}
