package nl.fontys.tournamentorganization.bll.services;


import org.springframework.transaction.annotation.Transactional;
import nl.fontys.tournamentorganization.Api.DTOs.Chat.ChatMessageRequestDTO;
import nl.fontys.tournamentorganization.Api.DTOs.Chat.ChatMessageResponeDTO;
import nl.fontys.tournamentorganization.Api.Exceptions.TeamNotFoundException;
import nl.fontys.tournamentorganization.Api.Exceptions.UserNotFoundException;
import nl.fontys.tournamentorganization.bll.Domains.ChatMessageDomain;
import nl.fontys.tournamentorganization.bll.Domains.TeamDomain;
import nl.fontys.tournamentorganization.bll.Domains.UserDomain;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.ChatMessageRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.TeamRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ChatService {

    private final TeamRepository teamRepository;

    private final UserRepository userRepository;

    private final ChatMessageRepository chatMessageRepository;


    public ChatService(TeamRepository teamRepository, UserRepository userRepository, ChatMessageRepository chatMessageRepository) {
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
        this.chatMessageRepository = chatMessageRepository;
    }

    @Transactional
    public ChatMessageResponeDTO createMessage(
            Long teamId,
            Long userId,
            ChatMessageRequestDTO request) {

        TeamDomain teamDomain = teamRepository.findById(teamId)
                .orElseThrow(TeamNotFoundException::new );

        UserDomain userDomain = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException(userId));

        if (!teamDomain.hasMember(userId)) {
            throw new AccessDeniedException(
                    "You are not a member of this team"
            );
        }

        if (request.message() == null ||
                request.message().isBlank() ||
                request.message().length() > 400) {

            throw new IllegalArgumentException(
                    "Invalid message"
            );
        }

        ChatMessageDomain chatMessageDomain = new ChatMessageDomain(
                UUID.randomUUID(),
                teamId,
                userDomain.getId(),
                request.message().trim(),
                Instant.now()
        );

        chatMessageRepository.save(chatMessageDomain);

        return new ChatMessageResponeDTO(
                UUID.randomUUID(),
                teamId,
                userDomain.getUsername(),
                request.message().trim(),
                Instant.now()
        );

    }

    @Transactional(readOnly = true)
    public List<ChatMessageResponeDTO> getChatHistory(
            Long teamId,
            Long userId) {

        TeamDomain teamDomain = teamRepository.findById(teamId)
                .orElseThrow(TeamNotFoundException::new);

        if (!teamDomain.hasMember(userId)) {
            throw new AccessDeniedException(
                    "You are not a member of this team"
            );
        }

        return chatMessageRepository.getAllByTeamId(teamId)
                .stream()
                .map(message -> {
                    UserDomain sender = userRepository
                            .findById(message.getSenderId())
                            .orElseThrow(() ->
                                    new UserNotFoundException(message.getSenderId()));

                    return new ChatMessageResponeDTO(
                            message.getId(),
                            message.getTeamId(),
                            sender.getUsername(),
                            message.getContent(),
                            message.getCreatedAt()
                    );
                })
                .toList();
    }


}
