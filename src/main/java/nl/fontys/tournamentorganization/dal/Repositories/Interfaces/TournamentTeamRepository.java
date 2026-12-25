package nl.fontys.tournamentorganization.dal.Repositories.Interfaces;

import nl.fontys.tournamentorganization.bll.Domains.TournamentDomain;
import nl.fontys.tournamentorganization.bll.Domains.TournamentTeamDomain;

import java.util.List;
import java.util.Optional;

public interface TournamentTeamRepository {

    boolean existsByTournamentIdAndTeamId(
            Long tournamentId, Long teamId);

    List<TournamentTeamDomain> findAllByTournament_Id(
            Long tournamentId);

    long countByTournamentId(Long tournamentId);

    Optional<TournamentTeamDomain> findByTournament_IdAndTeam_Id(
            Long tournamentId, Long teamId);

    TournamentTeamDomain save(TournamentTeamDomain tournamentTeamDomain);
}
