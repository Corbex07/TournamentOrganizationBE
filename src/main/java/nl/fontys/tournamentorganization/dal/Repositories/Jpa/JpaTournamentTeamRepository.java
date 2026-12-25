package nl.fontys.tournamentorganization.dal.Repositories.Jpa;

import nl.fontys.tournamentorganization.dal.Entities.TournamentTeam;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JpaTournamentTeamRepository extends JpaRepository<TournamentTeam, Long> {

    boolean existsByTournament_IdAndTeam_TeamId(
            Long tournamentId, Long teamId);

    List<TournamentTeam> findAllByTournament_Id(
            Long tournamentId);

    long countByTournament_Id(Long tournamentId);

    Optional<TournamentTeam> findByTournament_IdAndTeam_TeamId(
            Long tournamentId, Long teamId);
}

