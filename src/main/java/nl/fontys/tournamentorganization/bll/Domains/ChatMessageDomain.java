package nl.fontys.tournamentorganization.bll.Domains;

import java.time.Instant;
import java.util.UUID;

public class ChatMessageDomain {

    private UUID id;
    private Long teamId;
    private Long senderId;
    private String content;
    private Instant createdAt;

    public ChatMessageDomain() {
    }

    public ChatMessageDomain(UUID id, Long teamId, Long senderId,
                             String content, Instant createdAt) {
        this.id = id;
        this.teamId = teamId;
        this.senderId = senderId;
        this.content = content;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Long getTeamId() {
        return teamId;
    }

    public void setTeamId(Long teamId) {
        this.teamId = teamId;
    }

    public Long getSenderId() {
        return senderId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}