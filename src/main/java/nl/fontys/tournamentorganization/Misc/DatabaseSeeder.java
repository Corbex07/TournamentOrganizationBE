package nl.fontys.tournamentorganization.Misc;

import nl.fontys.tournamentorganization.bll.enums.Roles;
import nl.fontys.tournamentorganization.bll.enums.TeamStatus;
import nl.fontys.tournamentorganization.bll.enums.TournamentStatus;
import nl.fontys.tournamentorganization.dal.Entities.Team;
import nl.fontys.tournamentorganization.dal.Repositories.Jpa.JpaTeamRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Jpa.JpaTournamentRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Jpa.JpaUserRepository;
import nl.fontys.tournamentorganization.dal.Entities.Tournament;
import nl.fontys.tournamentorganization.dal.Entities.Users;
import org.jspecify.annotations.NonNull;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final JpaUserRepository userRepository;

    private final JpaTeamRepository teamRepository;

    private final JpaTournamentRepository tournamentRepository;

    private final PasswordEncoder passwordEncoder;


    public DatabaseSeeder(
            JpaUserRepository userRepository, JpaTeamRepository teamRepository,
            JpaTournamentRepository tournamentRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.teamRepository = teamRepository;
        this.tournamentRepository = tournamentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String @NonNull ... args) {

        if (userRepository.count() > 0) {
            return;
        }

        Users organiser1 = new Users(
                "testUser1",
                "test@gmail.com",
                passwordEncoder.encode("password"),
                Roles.Organiser
        );

        Users organiser2 = new Users(
                "testUser2",
                "test2@gmail.com",
                passwordEncoder.encode("password"),
                Roles.Organiser
        );

        Users player1 = new Users(
                "player1",
                "player1@test.com",
                passwordEncoder.encode("password"),
                Roles.User
        );

        userRepository.save(organiser1);
        userRepository.save(organiser2);
        userRepository.save(player1);

        Tournament tournament1 = new Tournament(
                "Fontys Valorant Cup",
                organiser1,
                null,
                8,
                LocalDateTime.of(2027, 9, 19, 18, 0),
                LocalDateTime.of(2027, 9, 20, 18, 0),
                24,
                TournamentStatus.Open
        );

        Tournament tournament2 = new Tournament(
                "Weekend Warriors Cup",
                organiser2,
                "this is a wonderful test",
                16,
                LocalDateTime.of(2027, 9, 25, 18, 0),
                LocalDateTime.of(2027, 9, 26, 18, 0),
                48,
                TournamentStatus.Open
        );

        Tournament tournament3 = new Tournament(
                "Benelux Amateur Open",
                organiser1,
                null,
                8,
                LocalDateTime.of(2027, 10, 2, 20, 0),
                LocalDateTime.of(2027, 10, 3, 14, 0),
                24,
                TournamentStatus.Open

        );

        Tournament tournament4 = new Tournament(
                "Friday Night Valorant",
                organiser2,
                null,
                8,
                LocalDateTime.of(2027, 10, 8, 18, 0),
                LocalDateTime.of(2027, 10, 8, 20, 0),
                24,
                TournamentStatus.Open
        );

        Tournament tournament5 = new Tournament(
                "Autumn Clash",
                organiser1,
                null,
                16,
                LocalDateTime.of(2027, 10, 15, 23, 59),
                LocalDateTime.of(2027, 10, 17, 13, 0),
                48,
                TournamentStatus.Open
        );

        Tournament tournament6 = new Tournament(
                "Fontys Esports Championship",
                organiser2,
                null,
                16,
                LocalDateTime.of(2027, 10, 22, 18, 0),
                LocalDateTime.of(2027, 10, 23, 12, 0),
                48,
                TournamentStatus.Open
        );

        Tournament tournament7 = new Tournament(
                "Halloween Showdown",
                organiser1,
                null,
                8,
                LocalDateTime.of(2027, 10, 29, 20, 0),
                LocalDateTime.of(2027, 10, 31, 18, 0),
                24,
                TournamentStatus.Open
        );

        Tournament tournament8 = new Tournament(
                "Winter Qualifier",
                organiser2,
                null,
                16,
                LocalDateTime.of(2027, 11, 12, 23, 59),
                LocalDateTime.of(2027, 11, 14, 14, 0),
                48,
                TournamentStatus.Open
        );

        tournamentRepository.saveAll(List.of(
                tournament1,
                tournament2,
                tournament3,
                tournament4,
                tournament5,
                tournament6,
                tournament7,
                tournament8
        ));

        Team team1 = new Team(
                "Fontys Esports",
                "FONTYS1234",
                player1,
                List.of()
        );

        team1.setStatus(TeamStatus.Active);

        teamRepository.save(team1);

        team1.addMember(player1);

        userRepository.save(player1);
    }
}
