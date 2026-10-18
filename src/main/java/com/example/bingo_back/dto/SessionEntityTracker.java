package com.example.bingo_back.dto;
import com.example.bingo_back.entity.SessionEntity;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
public class SessionEntityTracker {
    private Long lastTime;
    private SessionEntity sessionEntity;
}

