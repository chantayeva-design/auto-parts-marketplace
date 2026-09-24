package com.example.autopartsmarketplace.message.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class MessageResponseDto {

    private Long id;

    private Long senderId;
    private String senderName;

    private Long recipientId;
    private String recipientName;

    private String text;
    private LocalDateTime createdAt;
}
