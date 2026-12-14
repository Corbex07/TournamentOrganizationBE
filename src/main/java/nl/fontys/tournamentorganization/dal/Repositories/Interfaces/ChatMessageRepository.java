package nl.fontys.tournamentorganization.dal.Repositories.Interfaces;

import nl.fontys.tournamentorganization.bll.Domains.ChatMessageDomain;

import java.util.List;

public interface ChatMessageRepository {

    ChatMessageDomain save(ChatMessageDomain chatMessageDomain);

    List<ChatMessageDomain> getAllByTeamId(Long id);

}
