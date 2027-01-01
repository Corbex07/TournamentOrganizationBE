package nl.fontys.tournamentorganization.Misc;

import nl.fontys.tournamentorganization.bll.enums.Roles;
import nl.fontys.tournamentorganization.bll.enums.TeamStatus;
import nl.fontys.tournamentorganization.bll.enums.TournamentStatus;
import nl.fontys.tournamentorganization.dal.Entities.Team;
import nl.fontys.tournamentorganization.dal.Entities.Tournament;
import nl.fontys.tournamentorganization.dal.Entities.Users;
import nl.fontys.tournamentorganization.dal.Repositories.Jpa.JpaTeamRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Jpa.JpaTournamentRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Jpa.JpaUserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@Profile("test")
public class DatabaseSeeder implements CommandLineRunner {

    private static final int ORGANISER_COUNT = 3;
    private static final int TEAM_COUNT = 16;
    private static final int PLAYERS_PER_TEAM = 5;
    private static final int TOURNAMENT_COUNT = 10;

    private static final String DEFAULT_PASSWORD = "password";

    private final JpaUserRepository userRepository;
    private final JpaTeamRepository teamRepository;
    private final JpaTournamentRepository tournamentRepository;
    private final PasswordEncoder passwordEncoder;

    private final Random random = new Random(42);

    public DatabaseSeeder(
            JpaUserRepository userRepository,
            JpaTeamRepository teamRepository,
            JpaTournamentRepository tournamentRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.teamRepository = teamRepository;
        this.tournamentRepository = tournamentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {

        List<Users> organisers = seedOrganisers();
        seedTeams();
        seedTournaments(organisers);
    }

    private List<Users> seedOrganisers() {

        List<Users> organisers = new ArrayList<>();

        for (int i = 1; i <= ORGANISER_COUNT; i++) {

            Users organiser = getOrCreateUser(
                    "organiser" + i,
                    "organiser" + i + "@seed.test",
                    Roles.Organiser
            );

            organisers.add(organiser);
        }

        return organisers;
    }

    private void seedTeams() {

        for (int i = 1; i <= TEAM_COUNT; i++) {

            String teamName = "Seed Team " + i;

            boolean exists = teamRepository.findAll()
                    .stream()
                    .anyMatch(team ->
                            team.getTeamName().equals(teamName));

            if (exists) {
                continue;
            }

            List<Users> players = new ArrayList<>();

            for (int j = 1; j <= PLAYERS_PER_TEAM; j++) {

                String username = "player" + i + "_" + j;

                Users player = getOrCreateUser(
                        username,
                        username + "@seed.test",
                        Roles.User
                );

                players.add(player);
            }

            Users captain = players.getFirst();

            Team team = new Team(
                    teamName,
                    "SEED" + String.format("%06d", i),
                    captain,
                    new ArrayList<>()
            );

            team.setStatus(TeamStatus.Active);

            team = teamRepository.save(team);

            for (Users player : players) {
                team.addMember(player);
            }

            teamRepository.save(team);
            userRepository.saveAll(players);
        }
    }

    private void seedTournaments(List<Users> organisers) {

        LocalDateTime now = LocalDateTime.now();

        for (int i = 1; i <= TOURNAMENT_COUNT; i++) {

            String name = "Seed Valorant Cup " + i;

            boolean exists = tournamentRepository.findAll()
                    .stream()
                    .anyMatch(tournament ->
                            tournament.getName().equals(name));

            if (exists) {
                continue;
            }

            Users organiser = organisers.get(
                    (i - 1) % organisers.size()
            );

            int maxTeams = random.nextBoolean() ? 8 : 16;

            LocalDateTime start = now
                    .plusDays(i * 3L)
                    .withHour(18)
                    .withMinute(0)
                    .withSecond(0)
                    .withNano(0);

            LocalDateTime end = start.plusDays(1);

            Tournament tournament = new Tournament(
                    name,
                    organiser,
                    "Automatically generated tournament",
                    maxTeams,
                    start,
                    end,
                    maxTeams * 3,
                    TournamentStatus.Open
            );

            tournamentRepository.save(tournament);
        }
    }

    private Users getOrCreateUser(
            String username,
            String email,
            Roles role
    ) {

        return userRepository.findAll()
                .stream()
                .filter(user -> user.getEmail().equals(email))
                .findFirst()
                .orElseGet(() -> userRepository.save(
                        new Users(
                                username,
                                email,
                                passwordEncoder.encode(
                                        DEFAULT_PASSWORD
                                ),
                                role
                        )
                ));
    }
}