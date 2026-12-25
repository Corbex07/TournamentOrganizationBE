package nl.fontys.tournamentorganization.Api.Exceptions;

public class InsufficientTeamMembersException extends RuntimeException {
    public InsufficientTeamMembersException(Long id) {

        super("team with the id of " + id + " has too little members to participate in a valorant tournament");
    }
}
