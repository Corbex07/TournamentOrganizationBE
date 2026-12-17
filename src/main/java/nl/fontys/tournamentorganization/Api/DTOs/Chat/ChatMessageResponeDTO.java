package nl.fontys.tournamentorganization.Api.DTOs.Chat;

import java.time.Instant;
import java.util.UUID;

public record ChatMessageResponeDTO(
        UUID id,
        Long teamId,
        String senderName,
        String content,
        Instant createdAt

) {
}
