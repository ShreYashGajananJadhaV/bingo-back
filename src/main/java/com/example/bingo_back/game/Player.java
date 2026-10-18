package com.example.bingo_back.game;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class Player {

    public Player(){
        // TODO document why this constructor is empty
    }

    private String name;
    private Map<String,String> data;
    private String rowsCompleted;
}
