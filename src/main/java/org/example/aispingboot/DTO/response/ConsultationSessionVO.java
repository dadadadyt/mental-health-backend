package org.example.aispingboot.DTO.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ConsultationSessionVO {

    private Long id;

    private Long userId;

    private String username;

    private String userNickname;

    private String sessionTitle;

    private String lastMessageContent;

    private LocalDateTime lastMessageTime;

    private Integer messageCount;

    private LocalDateTime startedAt;
}
