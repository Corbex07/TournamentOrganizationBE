package nl.fontys.tournamentorganization.Api.Exceptions;

public class TeamInTournamentException extends RuntimeException {
    public TeamInTournamentException(Long id, Long tournamentId) {
        super("Team with ID " + id + " already in tournament " + tournamentId);
    }
}
