package nl.fontys.tournamentorganization.dal.Mappers;

import nl.fontys.tournamentorganization.bll.Domains.TeamDomain;
import nl.fontys.tournamentorganization.bll.Domains.UserDomain;
import nl.fontys.tournamentorganization.dal.Entities.Users;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    private  TeamMapper teamMapper;

    public UserDomain toDomain(Users entity) {
        UserDomain domain = new UserDomain(
                entity.getId(),
                entity.getUsername(),
                entity.getEmail(),
                entity.getPasswordHash()
        );

        if (entity.getTeam() != null) {
            domain.setTeamId(entity.getTeam().getTeamId());
        }

        return domain;
    }

    public Users toEntity(UserDomain domain) {
        Users entity = new Users(
                domain.getUsername(),
                domain.getEmail(),
                domain.getPasswordHash()
        );

        if (domain.getId() != null) {
            entity.setId(domain.getId());
        }

        return entity;
    }
}