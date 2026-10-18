package com.example.bingo_back.game;

import com.example.bingo_back.components.Cacheables;
import com.example.bingo_back.entity.SessionEntity;
import com.example.bingo_back.repository.SessionEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Component
public class Game {

    @Autowired
    private WinningCriteria winningCriteria;

    @Autowired
    private SessionEntityRepository sessionEntityRepository;

    @Autowired
    private Cacheables cacheables;

    public Player getOppotionPlayer(List<Player> playerList, String sender){
        Player player = null;
        if (playerList.get(0) != null && playerList.get(0).getName().equals(sender)){
            player = playerList.get(1);
        }
        else {
            player = playerList.get(0);
        }
        return player;

    }

    public Player getCurrentPlayer(List<Player> playerList, String sender){
        Player player = null;
        if (playerList.get(0) != null && playerList.get(0).getName().equals(sender)){
            player = playerList.get(0);
        }
        else {
            player = playerList.get(1);
        }
        return player;
    }

    public String getCheckedNumber(Player player, String id){
        Map<String, String> hashmap = player.getData();

        String number = "";
        for (Map.Entry<String,String> entry: hashmap.entrySet()){
            if (entry.getKey().equals(id)){
                number = entry.getValue();
                break;
            }
        }
        return number;
    }

    public String getCheckedNumberOppositionId(Player player, String checkedNumber){
        Map<String, String> hashmap = player.getData();

        String id = "";
        for (Map.Entry<String, String> entry: hashmap.entrySet()){
            if (entry.getValue().equals(checkedNumber)){
                id = entry.getKey();
                break;
            }
        }
        return id;
    }



    public List<Player> checkWin(SessionEntity sessionEntity, String currId, String sender, String oppositionId, String recipient, String groupId){


        List<Player> players = sessionEntity.getPlayers();

        List<Player> winningPlayers = null;
        for (Player player: players) {
            int index = sessionEntity.getPlayers().indexOf(player);

            Map<String, String> playerData = player.getData();
            int rowsCompleted = Integer.parseInt(player.getRowsCompleted());
            String id = null;
            if (player.getName().equals(sender)){
                id = currId;
            }
            else {
                id = oppositionId;
            }
            playerData.remove(id);
            int[][] winning_arr = winningCriteria.getWinningMap().get(id);

            for (int[] curr_winning_arr : winning_arr) {
                int count = 0;
                for (int tableId : curr_winning_arr){
                    if (playerData.containsKey(String.valueOf(tableId))){
                        break;
                    }
                    count++;
                }
                if (count == 5){
                    rowsCompleted++;
                }
            }

            player.setData(playerData);
            player.setRowsCompleted(String.valueOf(rowsCompleted));
            sessionEntity.getPlayers().set(index, player);
            if (rowsCompleted >= 5){
                if (winningPlayers == null){
                    winningPlayers = new ArrayList<>();
                }
                winningPlayers.add(player);
            }
        }
        return winningPlayers;

    }
}
