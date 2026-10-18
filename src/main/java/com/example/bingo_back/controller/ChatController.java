package com.example.bingo_back.controller;

import com.example.bingo_back.components.Cacheables;
import com.example.bingo_back.dto.ChatMessage;
import com.example.bingo_back.dto.DataMap;
import com.example.bingo_back.dto.AlternateGameStatus;
import com.example.bingo_back.dto.SessionEntityTracker;
import com.example.bingo_back.entity.SessionEntity;
import com.example.bingo_back.game.Player;
import com.example.bingo_back.repository.SessionEntityRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import com.example.bingo_back.game.Game;

import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

@Controller
public class ChatController {

    @Autowired
    private Cacheables cacheables;

    @Autowired
    private Game game;

    private final SimpMessagingTemplate messagingTemplate;


    private final SessionEntityRepository sessionEntityRepository;

    public ChatController(SimpMessagingTemplate messagingTemplate, SessionEntityRepository repository){
        this.messagingTemplate = messagingTemplate;
        this.sessionEntityRepository = repository;
    }

    @MessageMapping("/sendToUser")
    public void sendToUser(ChatMessage message){
        System.out.println(message.getSender()+" is in controller" + message.getMessage());

        String sender = message.getSender();

        ReentrantLock lock = cacheables.getGroupIdLocks().computeIfAbsent(message.getGroupId(), k -> new ReentrantLock());
        lock.lock();
        System.out.println(message.getSender()+" is accessing lock");

        SessionEntity sessionEntity = sessionEntityRepository.findById(message.getGroupId());
        List<Player> playerList = sessionEntity.getPlayers();
        Player oppositionPlayer = game.getOppotionPlayer(playerList, sender);
        Player currPlayer = game.getCurrentPlayer(playerList, sender);

        String recipient = oppositionPlayer.getName();

        String numberChecked = game.getCheckedNumber(currPlayer, message.getMessage());

        //current player table ID
        String currId = message.getMessage();

        //opposition player table ID
        String oppositionId = game.getCheckedNumberOppositionId(oppositionPlayer, numberChecked);


        List<Player> playersWon  = game.checkWin(sessionEntity, currId, sender,oppositionId, recipient, message.getGroupId());


        AlternateGameStatus alternateGameStatus3 = AlternateGameStatus.builder().playerChance(playersWon == null).message(oppositionId).won(false).rowsCompleted(sessionEntity.getPlayers().get(0).getName().equals(recipient.trim()) ? sessionEntity.getPlayers().get(0).getRowsCompleted(): sessionEntity.getPlayers().get(1).getRowsCompleted()).opponentName(sessionEntity.getPlayers().get(0).getName().equals(recipient.trim())? sessionEntity.getPlayers().get(1).getName() : sessionEntity.getPlayers().get(0).getName()).build();
        messagingTemplate.convertAndSendToUser(message.getGroupId(), "/"+recipient, alternateGameStatus3);

        AlternateGameStatus alternateGameStatus4 = AlternateGameStatus.builder().playerChance(false).message(currId).won(false).rowsCompleted(sessionEntity.getPlayers().get(0).getName().equals(sender.trim()) ? sessionEntity.getPlayers().get(0).getRowsCompleted(): sessionEntity.getPlayers().get(1).getRowsCompleted()).opponentName(sessionEntity.getPlayers().get(0).getName().equals(sender.trim())? sessionEntity.getPlayers().get(1).getName() : sessionEntity.getPlayers().get(0).getName()).build();
        messagingTemplate.convertAndSendToUser(message.getGroupId(), "/"+sender, alternateGameStatus4);

        System.out.println(messagingTemplate.getUserDestinationPrefix() + message.getGroupId()+"/"+sender);

        if (playersWon != null){
            //winning situation
            if (playersWon.size() == 2){
                // if both the players won------
                Player player1 = playersWon.get(0);
                Player player2 = playersWon.get(1);

                AlternateGameStatus alternateGameStatus = AlternateGameStatus.builder().message("BOTH PLAYERS WON THE GAME").playerChance(false).won(true).rowsCompleted(player1.getRowsCompleted()).opponentName(player2.getName()).build();
                AlternateGameStatus alternateGameStatus1 = AlternateGameStatus.builder().message("BOTH PLAYERS WON THE GAME").playerChance(false).won(true).rowsCompleted(player2.getRowsCompleted()).opponentName(player1.getName()).build();

                messagingTemplate.convertAndSendToUser(message.getGroupId(), "/"+player1.getName(), alternateGameStatus);
                messagingTemplate.convertAndSendToUser(message.getGroupId(), "/"+player2.getName(), alternateGameStatus1);

            }
            else {
                Player player = playersWon.get(0);
                Player opponentPlayer = sessionEntity.getPlayers().get(0).equals(player) ? sessionEntity.getPlayers().get(1) : sessionEntity.getPlayers().get(0);


                AlternateGameStatus alternateGameStatus = AlternateGameStatus.builder().message("CONGRATULATIONS YOU WON THE GAME").playerChance(false).won(true).rowsCompleted(player.getRowsCompleted()).opponentName(opponentPlayer.getName()).build();
                AlternateGameStatus alternateGameStatus1 = AlternateGameStatus.builder().message("UNFORTUNATELY YOU LOST THE GAME").playerChance(false).won(false).rowsCompleted(opponentPlayer.getRowsCompleted()).opponentName(player.getName()).build();

                messagingTemplate.convertAndSendToUser(message.getGroupId(), "/"+player.getName(), alternateGameStatus);
                messagingTemplate.convertAndSendToUser(message.getGroupId(), "/"+opponentPlayer.getName(), alternateGameStatus1);
            }
        }
        sessionEntityRepository.save(sessionEntity, message.getGroupId());

        System.out.println(message.getSender()+" is removing lock");
        lock.unlock();



    }



    @MessageMapping("/sendPlayerMap")
        public void handleMap(DataMap dataMap) {
//              ReentrantLock lock = cacheables.getGroupIdLocks().get(dataMap.getGroupId());

                System.out.println(dataMap.getName()+" am in Map allocator");

//              lock.lock();

                System.out.println(dataMap.getName()+" is acccessing the updation sync block");
                System.out.println(dataMap.getName()+" sent data "+ dataMap.getConstValMap());


                SessionEntityTracker sessionEntityTracker = cacheables.getTempCache().get(dataMap.getGroupId());

                List<Player> playerList = sessionEntityTracker.getSessionEntity().getPlayers();
                for (Player player : playerList) {
                    System.out.println("IS SENT NAME AND REGISTERED NAME EQUAL ---"+dataMap.getName().trim().equals(player.getName()));
                    System.out.println(player.getName().length() + "   "+ dataMap.getName().length());
                    if (player.getName().equals(dataMap.getName().trim())) {
                        player.setData(dataMap.getConstValMap());
                        break;
                    }
                }

                System.out.println(sessionEntityTracker.getSessionEntity().getPlayers().get(0).getData());
                cacheables.getTempCache().put(dataMap.getGroupId(), sessionEntityTracker);

                if (sessionEntityTracker.getSessionEntity().getPlayers().size() == 2){
                    System.out.println(sessionEntityTracker.getSessionEntity().getPlayers().get(1).getData());
                }

                System.out.println("Removing Lock by "+ dataMap.getName());
                if (sessionEntityTracker.getSessionEntity().getPlayers().size() == 2 && sessionEntityTracker.getSessionEntity().getPlayers().get(1).getData() != null && sessionEntityTracker.getSessionEntity().getPlayers().get(0).getData() != null){
                    System.out.println("Lock removed from storage by "+dataMap.getName());
                    cacheables.getGroupIdLocks().remove(dataMap.getGroupId());
                    cacheables.getTempCache().remove(dataMap.getGroupId());
                    sessionEntityRepository.save(sessionEntityTracker.getSessionEntity(), dataMap.getGroupId());
                    AlternateGameStatus alternateGameStatus = AlternateGameStatus.builder().message(null).playerChance(true).won(false).opponentName(sessionEntityTracker.getSessionEntity().getPlayers().get(1).getName()).build();
                    AlternateGameStatus alternateGameStatus1 = AlternateGameStatus.builder().message(null).playerChance(false).won(false).opponentName(sessionEntityTracker.getSessionEntity().getPlayers().get(0).getName()).build();
                    messagingTemplate.convertAndSend("/queue/"+dataMap.getGroupId(),"GAME STARTED");
                    messagingTemplate.convertAndSendToUser(dataMap.getGroupId(), "/"+sessionEntityTracker.getSessionEntity().getPlayers().get(0).getName(), alternateGameStatus);
                    messagingTemplate.convertAndSendToUser(dataMap.getGroupId(), "/"+sessionEntityTracker.getSessionEntity().getPlayers().get(1).getName(), alternateGameStatus1);
                }


//            lock.unlock();




        }

}
