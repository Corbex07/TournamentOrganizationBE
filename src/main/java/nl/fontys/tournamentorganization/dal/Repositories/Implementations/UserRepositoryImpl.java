package nl.fontys.tournamentorganization.dal.Repositories.Implementations;

import nl.fontys.tournamentorganization.bll.Domains.UserDomain;
import nl.fontys.tournamentorganization.dal.Mappers.UserMapper;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.UserRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Jpa.JpaTeamRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Jpa.JpaUserRepository;
import nl.fontys.tournamentorganization.dal.Entities.Users;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepositoryImpl implements UserRepository {

    private final JpaUserRepository jpaUserRepository;

    private final JpaTeamRepository jpaTeamRepository;

    private final UserMapper userMapper;

    public UserRepositoryImpl(
            JpaUserRepository jpaRepository, JpaTeamRepository jpaTeamRepository,
            UserMapper userMapper
    ) {
        this.jpaUserRepository = jpaRepository;
        this.jpaTeamRepository = jpaTeamRepository;
        this.userMapper = userMapper;
    }

    @Override
    public Optional<UserDomain> findById(Long id) {
        return jpaUserRepository.findById(id)
                .map(userMapper::toDomain);

    }

    @Override
    public Optional<UserDomain> findByUsername(String username) {
        return jpaUserRepository.findByUsername(username)
                .map(userMapper::toDomain);
    }

    @Override
    public Optional<UserDomain> findByEmail(String email) {
        return jpaUserRepository.findByEmail(email)
                .map(userMapper::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaUserRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByUsername(String username) {
        return jpaUserRepository.existsByUsername(username);
    }

    @Override
    public UserDomain save(UserDomain domain) {
        Users entity = userMapper.toEntity(domain);

        if (domain.getTeamId() != null) {
            entity.setTeam(
                    jpaTeamRepository.getReferenceById(domain.getTeamId())
            );
        }

        Users savedEntity = jpaUserRepository.save(entity);

        return userMapper.toDomain(savedEntity);
    }
}
