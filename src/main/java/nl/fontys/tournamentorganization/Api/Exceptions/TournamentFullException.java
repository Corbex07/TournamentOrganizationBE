package nl.fontys.tournamentorganization.Api.Exceptions;

public class TournamentFullException extends RuntimeException {
    public TournamentFullException(Long id) {

        super("Tournament with the id " + id + " is already at maximum capacity.");
    }
}
