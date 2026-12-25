package nl.fontys.tournamentorganization.dal.Repositories.Implementations;

import nl.fontys.tournamentorganization.bll.Domains.TournamentTeamDomain;
import nl.fontys.tournamentorganization.dal.Entities.Tournament;
import nl.fontys.tournamentorganization.dal.Entities.TournamentTeam;
import nl.fontys.tournamentorganization.dal.Mappers.TournamentTeamMapper;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.TournamentTeamRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Jpa.JpaTournamentTeamRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TournamentTeamRepositoryImpl implements TournamentTeamRepository {
    private final JpaTournamentTeamRepository jpaRepository;

    private final TournamentTeamMapper tournamentTeamMapper;

    public TournamentTeamRepositoryImpl(JpaTournamentTeamRepository jpaRepository, TournamentTeamMapper tournamentTeamMapper) {
        this.jpaRepository = jpaRepository;
        this.tournamentTeamMapper = tournamentTeamMapper;
    }

    @Override
    public boolean existsByTournament_IdAndTeam_Id(Long tournamentId, Long teamId) {
        return jpaRepository.existsByTournament_IdAndTeam_TeamId(tournamentId, teamId);
    }

    @Override
    public List<TournamentTeamDomain> findAllByTournament_Id(Long tournamentId) {
        return jpaRepository.findAllByTournament_Id(tournamentId).stream()
                .map(tournamentTeamMapper::toDomain)
                .toList();
    }

    @Override
    public long countByTournament_Id(Long tournamentId) {
        return jpaRepository.countByTournament_Id(tournamentId);
    }

    @Override
    public Optional<TournamentTeamDomain> findByTournament_IdAndTeam_Id(Long tournamentId, Long teamId) {
        return jpaRepository.findByTournament_IdAndTeam_TeamId(tournamentId, teamId )
                .map(tournamentTeamMapper::toDomain);
    }

    @Override
    public TournamentTeamDomain save(TournamentTeamDomain tournamentTeamDomain) {

        TournamentTeam entity = tournamentTeamMapper.toEntity(tournamentTeamDomain);

        TournamentTeam saved = jpaRepository.save(entity);

        return tournamentTeamMapper.toDomain(saved);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
