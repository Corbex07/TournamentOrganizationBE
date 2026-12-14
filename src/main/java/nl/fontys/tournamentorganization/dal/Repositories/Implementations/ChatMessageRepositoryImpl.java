package nl.fontys.tournamentorganization.dal.Repositories.Implementations;

import nl.fontys.tournamentorganization.bll.Domains.ChatMessageDomain;
import nl.fontys.tournamentorganization.bll.Domains.TeamDomain;
import nl.fontys.tournamentorganization.dal.Entities.ChatMessage;
import nl.fontys.tournamentorganization.dal.Entities.Team;
import nl.fontys.tournamentorganization.dal.Mappers.ChatMessageMapper;
import nl.fontys.tournamentorganization.dal.Mappers.TeamMapper;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.ChatMessageRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Jpa.JpaChatMessageRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Jpa.JpaTeamRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Jpa.JpaUserRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ChatMessageRepositoryImpl implements ChatMessageRepository {

    private final ChatMessageMapper chatMessageMapper;

    private final JpaChatMessageRepository jpaChatMessageRepository;

    private final JpaTeamRepository jpaTeamRepository;

    private final JpaUserRepository jpaUserRepository;

    public ChatMessageRepositoryImpl(ChatMessageMapper chatMessageMapper, JpaChatMessageRepository jpaChatMessageRepository, JpaTeamRepository jpaTeamRepository, JpaUserRepository jpaUserRepository) {
        this.chatMessageMapper = chatMessageMapper;
        this.jpaChatMessageRepository = jpaChatMessageRepository;
        this.jpaTeamRepository = jpaTeamRepository;
        this.jpaUserRepository = jpaUserRepository;
    }

    @Override
    public ChatMessageDomain save(ChatMessageDomain domain) {

        ChatMessage entity = chatMessageMapper.toEntity(domain);

        entity.setTeam(
                jpaTeamRepository.getReferenceById(domain.getTeamId())
        );

        entity.setSender(
                jpaUserRepository.getReferenceById(domain.getSenderId())
        );

        ChatMessage saved = jpaChatMessageRepository.save(entity);

        return chatMessageMapper.toDomain(saved);
    }

    @Override
    public List<ChatMessageDomain> getAllByTeamId(Long id) {
        return jpaChatMessageRepository.findAll()
            .stream()
            .map(chatMessageMapper::toDomain)
            .toList();
    }
}
