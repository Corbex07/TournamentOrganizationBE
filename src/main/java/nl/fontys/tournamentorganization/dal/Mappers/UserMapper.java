package nl.fontys.tournamentorganization.dal.Mappers;

import nl.fontys.tournamentorganization.bll.Domains.UserDomain;
import nl.fontys.tournamentorganization.dal.Entities.Users;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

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

        domain.setRole(entity.getRole());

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

        entity.setRole(domain.getRole());

        return entity;
    }
}