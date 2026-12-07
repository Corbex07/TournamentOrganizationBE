package nl.fontys.tournamentorganization.dal.Repositories.Interfaces;

import nl.fontys.tournamentorganization.bll.Domains.TeamDomain;
import nl.fontys.tournamentorganization.bll.Domains.TournamentDomain;

import java.util.List;
import java.util.Optional;

public interface TeamRepository {
    TeamDomain save(TeamDomain teamDomain);

    boolean existsByInviteCode(String code);

    Optional<TeamDomain> findTeamByInviteCode(String code);

    void addMember(String code, Long userId);

    Optional<TeamDomain> findById(Long id);

    List<TeamDomain> findAll();

}
