package nl.fontys.tournamentorganization.bll.Domains;

import java.time.LocalDateTime;

public class TournamentTeamDomain {

    private Long id;

    private TeamDomain team;

    private TournamentDomain tournament;

    private LocalDateTime registeredAt;

    public TournamentTeamDomain() {
    }

    public TournamentTeamDomain(
            Long id,
            TeamDomain team,
            TournamentDomain tournament,
            LocalDateTime registeredAt) {
        this.id = id;
        this.team = team;
        this.tournament = tournament;
        this.registeredAt = registeredAt;
    }

    public TournamentTeamDomain(
            TeamDomain team,
            TournamentDomain tournament,
            LocalDateTime registeredAt) {
        this.team = team;
        this.tournament = tournament;
        this.registeredAt = registeredAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TeamDomain getTeam() {
        return team;
    }

    public void setTeam(TeamDomain team) {
        this.team = team;
    }

    public TournamentDomain getTournament() {
        return tournament;
    }

    public void setTournament(TournamentDomain tournament) {
        this.tournament = tournament;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(LocalDateTime registeredAt) {
        this.registeredAt = registeredAt;
    }
}