package nl.fontys.tournamentorganization.Api.Exceptions;

public class UserNotCaptainException extends RuntimeException {
    public UserNotCaptainException(Long userId) {

            super("User with ID " + userId + " is not the captain of this team");

    }
}

