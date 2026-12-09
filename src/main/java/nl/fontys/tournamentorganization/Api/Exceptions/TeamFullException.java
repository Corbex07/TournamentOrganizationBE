package nl.fontys.tournamentorganization.Api.Exceptions;

public class TeamFullException extends RuntimeException {
    public TeamFullException() {
        super("Team already full");;
    }
}
