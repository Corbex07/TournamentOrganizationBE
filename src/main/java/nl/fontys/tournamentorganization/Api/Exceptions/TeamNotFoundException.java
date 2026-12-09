package nl.fontys.tournamentorganization.Api.Exceptions;

public class TeamNotFoundException extends RuntimeException {

    public TeamNotFoundException() {
        super("Team not found");
    }

    public TeamNotFoundException(String code) {

        super("User with code " + code + " not found");;
    }
}
