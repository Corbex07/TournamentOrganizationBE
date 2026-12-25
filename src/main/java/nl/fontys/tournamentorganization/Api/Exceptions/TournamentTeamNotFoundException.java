package nl.fontys.tournamentorganization.Api.Exceptions;

public class TournamentTeamNotFoundException extends RuntimeException {
    public TournamentTeamNotFoundException(Long teamId, Long tournamentId) {


        super("Team with the id of " + teamId + " is not found in tournament with the id of " + tournamentId);
    }
}
