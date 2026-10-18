package com.example.bingo_back.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
public class AlternateGameStatus {

    private boolean playerChance;

    private String message;

    private boolean won;

    private String rowsCompleted;

    private String opponentName;
}
