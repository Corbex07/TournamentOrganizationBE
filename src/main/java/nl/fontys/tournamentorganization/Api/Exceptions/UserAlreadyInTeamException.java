package nl.fontys.tournamentorganization.Api.Exceptions;

public class UserAlreadyInTeamException extends RuntimeException {
    public UserAlreadyInTeamException(Long id)  {
        super("User with ID " + id + " already in team");
    }
}
