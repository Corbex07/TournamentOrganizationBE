package nl.fontys.tournamentorganization.dal.Repositories.Jpa;

import nl.fontys.tournamentorganization.dal.Entities.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JpaTeamRepository extends JpaRepository<Team, Long> {
    boolean existsByInviteCode(String code);

    Optional<Team> findByInviteCode(String code);

    Optional<Team> findByTeamCaptain_Id(Long id);
}
