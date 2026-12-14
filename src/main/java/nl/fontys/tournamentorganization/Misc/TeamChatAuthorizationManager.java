package nl.fontys.tournamentorganization.Misc;

import nl.fontys.tournamentorganization.Api.Exceptions.TeamNotFoundException;
import nl.fontys.tournamentorganization.Api.Exceptions.UserNotFoundException;
import nl.fontys.tournamentorganization.bll.Domains.TeamDomain;
import nl.fontys.tournamentorganization.bll.Domains.UserDomain;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.TeamRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.messaging.access.intercept.MessageAuthorizationContext;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.transaction.annotation.Transactional;

import java.util.function.Supplier;

@Component
public class TeamChatAuthorizationManager
        implements AuthorizationManager<MessageAuthorizationContext<?>> {

    private final TeamRepository teamRepository;

    private final UserRepository userRepository;

    public TeamChatAuthorizationManager(TeamRepository teamRepository, UserRepository userRepository) {
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public AuthorizationDecision authorize(
            Supplier<? extends Authentication> authentication,
            MessageAuthorizationContext<?> context) {

        Authentication auth = authentication.get();

        System.out.println("Authentication type: " + auth.getClass().getName());
        System.out.println("Authenticated: " + auth.isAuthenticated());
        System.out.println("Variables: " + context.getVariables());

        // Verify JWT authentication
        if (!(auth instanceof JwtAuthenticationToken jwtAuth)
                || !auth.isAuthenticated()) {
            return new AuthorizationDecision(false);
        }

        // Retrieve IDs
        String teamIdValue = context.getVariables().get("teamId");
        String subject = jwtAuth.getToken().getSubject();

        // Check for missing IDs
        if (teamIdValue == null || subject == null) {
            return new AuthorizationDecision(false);
        }


        try {
            Long teamId = Long.valueOf(teamIdValue);
            Long userId = Long.valueOf(subject);

            TeamDomain teamDomain = teamRepository.findById(teamId)
                    .orElseThrow(TeamNotFoundException::new);

            userRepository.findById(userId)
                    .orElseThrow(() ->
                            new UserNotFoundException(userId));

            // Verify team membership
            return new AuthorizationDecision(
                    teamDomain.hasMember(userId)
            );

        } catch (NumberFormatException |
                 TeamNotFoundException |
                 UserNotFoundException exception) {

            return new AuthorizationDecision(false);
        }
    }
}
