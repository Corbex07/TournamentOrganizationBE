package nl.fontys.tournamentorganization.dal.Repositories.Jpa;

import nl.fontys.tournamentorganization.bll.Domains.TeamDomain;
import nl.fontys.tournamentorganization.dal.Entities.Team;
import nl.fontys.tournamentorganization.dal.Entities.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JpaTeamRepository extends JpaRepository<Team, Long> {
    boolean existsByInviteCode(String code);

    Optional<Team> findByInviteCode(String code);
}
