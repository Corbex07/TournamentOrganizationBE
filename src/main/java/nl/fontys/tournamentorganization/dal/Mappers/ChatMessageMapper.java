package nl.fontys.tournamentorganization.dal.Mappers;

import nl.fontys.tournamentorganization.bll.Domains.ChatMessageDomain;
import nl.fontys.tournamentorganization.bll.Domains.TeamDomain;
import nl.fontys.tournamentorganization.dal.Entities.ChatMessage;
import nl.fontys.tournamentorganization.dal.Entities.Team;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ChatMessageMapper {

    @Mapping(source = "team.teamId", target = "teamId")
    @Mapping(source = "sender.id", target = "senderId")
    ChatMessageDomain toDomain(ChatMessage entity);

    @Mapping(target = "team", ignore = true)
    @Mapping(target = "sender", ignore = true)
    ChatMessage toEntity(ChatMessageDomain domain);
}
