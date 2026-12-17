package nl.fontys.tournamentorganization.dal.Repositories.Jpa;

import nl.fontys.tournamentorganization.dal.Entities.TournamentTeam;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaTournamentTeamRepository extends JpaRepository<TournamentTeam, Long> {
}
