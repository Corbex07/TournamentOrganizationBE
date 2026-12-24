package nl.fontys.tournamentorganization.Api.Exceptions;

public class TeamInTournamentException extends RuntimeException {
    public TeamInTournamentException(Long id) {
        super("Team with ID " + id + " already in tournament");
    }
}
