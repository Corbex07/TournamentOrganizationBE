package nl.fontys.tournamentorganization.Api.Exceptions;

public class TournamentNotOpenException extends RuntimeException {
    public TournamentNotOpenException(Long Id) {
        super("Tournament with the id of" + Id + " is not open");
    }
}
