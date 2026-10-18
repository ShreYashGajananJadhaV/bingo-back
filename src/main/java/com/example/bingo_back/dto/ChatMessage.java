package com.example.bingo_back.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;

@Getter
@Setter
public class ChatMessage {

    private String sender;
    private String groupId;
    private String message;
}
