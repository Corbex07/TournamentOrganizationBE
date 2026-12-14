package nl.fontys.tournamentorganization.dal.Repositories.Jpa;

import nl.fontys.tournamentorganization.dal.Entities.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaChatMessageRepository extends JpaRepository<ChatMessage, UUID> {
}
