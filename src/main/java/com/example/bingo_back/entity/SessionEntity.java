package com.example.bingo_back.entity;



import com.example.bingo_back.game.Player;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "sessionentities")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionEntity {

    private List<Player> players;

}
