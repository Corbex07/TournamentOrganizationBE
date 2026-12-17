package nl.fontys.tournamentorganization.Api.controllers;

import nl.fontys.tournamentorganization.Api.DTOs.Chat.ChatMessageRequestDTO;
import nl.fontys.tournamentorganization.Api.DTOs.Chat.ChatMessageResponeDTO;
import nl.fontys.tournamentorganization.bll.services.ChatService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.Objects;

@Controller
public class ChatController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(
            ChatService chatService,
            SimpMessagingTemplate messagingTemplate) {

        this.chatService = chatService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/team/{teamId}/chat")
    public void sendMessage(
            @DestinationVariable Long teamId,
            @Payload ChatMessageRequestDTO request,
            Principal principal) {

        System.out.println("Chat controller triggered!");

        Long userId = Long.valueOf(principal.getName());

        System.out.println("User ID: " + userId);
        System.out.println("Team ID: " + teamId);

        ChatMessageResponeDTO message = chatService.createMessage(
                teamId,
                userId,
                request
        );

        System.out.println("Message created: " + message);

        messagingTemplate.convertAndSend(
                "/topic/team/" + teamId + "/chat",
                message
        );

        System.out.println("Message broadcasted!");
    }


}