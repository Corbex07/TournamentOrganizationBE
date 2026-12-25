package nl.fontys.tournamentorganization.dal.Repositories.Implementations;

import jakarta.transaction.Transactional;
import nl.fontys.tournamentorganization.Api.Exceptions.TeamNotFoundException;
import nl.fontys.tournamentorganization.Api.Exceptions.UserNotFoundException;
import nl.fontys.tournamentorganization.bll.Domains.TeamDomain;
import nl.fontys.tournamentorganization.dal.Entities.Team;
import nl.fontys.tournamentorganization.dal.Entities.Users;
import nl.fontys.tournamentorganization.dal.Mappers.TeamMapper;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.TeamRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Jpa.JpaTeamRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Jpa.JpaUserRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TeamRepositoryImpl implements TeamRepository {

    private final JpaTeamRepository jpaRepository;

    private final JpaUserRepository jpaUserRepository;

    private final TeamMapper teamMapper;

    public TeamRepositoryImpl(JpaTeamRepository jpaRepository, JpaUserRepository jpaUserRepository, TeamMapper teamMapper) {
        this.jpaRepository = jpaRepository;
        this.jpaUserRepository = jpaUserRepository;
        this.teamMapper = teamMapper;
    }

    @Override
    public TeamDomain save(TeamDomain teamDomain) {
        Team entity = teamMapper.toEntity(teamDomain);

        Team saved = jpaRepository.save(entity);

        return teamMapper.toDomain(saved);
    }

    @Override
    public boolean existsByInviteCode(String code) {
        return jpaRepository.existsByInviteCode(code);
    }

    @Override
    public Optional<TeamDomain> findTeamByInviteCode(String code) {
        return jpaRepository.findByInviteCode(code)
                .map(teamMapper::toDomain);
    }

    @Override
    @Transactional
    public void addMember(String code, Long userId) {
        Team team = jpaRepository.findByInviteCode(code)
                .orElseThrow(() ->
                        new TeamNotFoundException(code)
                );

        Users user = jpaUserRepository.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException(userId)
                );

        team.addMember(user);
    }

    @Override
    public Optional<TeamDomain> findById(Long id) {
        return jpaRepository.findById(id).map(teamMapper::toDomain);
    }

    @Override
    public List<TeamDomain> findAll() {
        return jpaRepository.findAll()
                .stream()
                .map(teamMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<TeamDomain> findByTeamCaptain_Id(Long userid) {
        return jpaRepository.findByTeamCaptain_Id(userid).map(teamMapper::toDomain);
    }

}
