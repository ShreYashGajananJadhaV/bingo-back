package com.example.bingo_back.game;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.HashMap;


@Getter
@Component
public class WinningCriteria {

    private final HashMap<String, int[][]> winningMap;

    public WinningCriteria(){
        winningMap = new HashMap<>();
        winningMap.put("1", new int[][]{{1,2,3,4,5}, {1,7,13,19,25}, {1,6,11,16,21}});
        winningMap.put("2", new int[][]{{1,2,3,4,5}, {2,7,12,17,22}});
        winningMap.put("3", new int[][]{{1,2,3,4,5}, {3,8,13,18,23}});
        winningMap.put("4", new int[][]{{1,2,3,4,5}, {4,9,14,19,24}});
        winningMap.put("5", new int[][]{{1,2,3,4,5}, {5,10,15,20,25}, {5,9,13,17,21}});

        winningMap.put("6", new int[][]{{6,7,8,9,10}, {1,6,11,16,21}});
        winningMap.put("7", new int[][]{{2,7,12,17,22}, {1,7,13,19,25}, {6,7,8,9,10}});
        winningMap.put("8", new int[][]{{3,8,13,18,23}, {6,7,8,9,10}});
        winningMap.put("9", new int[][]{{4,9,14,19,24}, {6,7,8,9,10}, {5,9,13,17,21}});
        winningMap.put("10", new int[][]{{5,10,15,20,25}, {6,7,8,9,10}});

        winningMap.put("11", new int[][]{{11,12,13,14,15}, {1,6,11,16,21}});
        winningMap.put("12", new int[][]{{2,7,12,17,22}, {11,12,13,14,15}});
        winningMap.put("13", new int[][]{{1,7,13,19,25}, {3,8,13,18,23}, {5,9,13,17,21}, {11,12,13,14,15}});
        winningMap.put("14", new int[][]{{4,9,14,19,24}, {11,12,13,14,15}});
        winningMap.put("15", new int[][]{{5,10,15,20,25}, {11,12,13,14,15}});

        winningMap.put("16", new int[][]{{16,17,18,19,20}, {1,6,11,16,21}});
        winningMap.put("17", new int[][]{{2,7,12,17,22}, {16,17,18,19,20}, {5,9,13,17,21}});
        winningMap.put("18", new int[][]{{3,8,13,18,23}, {16,17,18,19,20}});
        winningMap.put("19", new int[][]{{4,9,14,19,24}, {16,17,18,19,20}, {1,7,13,19,25}});
        winningMap.put("20", new int[][]{{5,10,15,20,25}, {16,17,18,19,20}});

        winningMap.put("21", new int[][]{{21,22,23,24,25}, {1,6,11,16,21},{5,9,13,17,21}});
        winningMap.put("22", new int[][]{{2,7,12,17,22}, {21,22,23,24,25}});
        winningMap.put("23", new int[][]{{3,8,13,18,23}, {21,22,23,24,25}});
        winningMap.put("24", new int[][]{{4,9,14,19,24}, {21,22,23,24,25}});
        winningMap.put("25", new int[][]{{5,10,15,20,25}, {1,7,13,19,25}, {21,22,23,24,25}});

    }

}

