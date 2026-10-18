package com.example.bingo_back.repository.dbrepos;

import com.example.bingo_back.entity.SessionEntity;
import com.example.bingo_back.game.Player;
import com.example.bingo_back.repository.SessionEntityRepository;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.query.Update;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Profile("dev")
public class MongoRepository implements SessionEntityRepository {



    private final MongoDatabase mongoDatabase;

    public MongoRepository(MongoDatabase mongoDatabase) {
        this.mongoDatabase = mongoDatabase;
    }

    @Override
    public List<SessionEntity> findAll() {
        return null;
    }

    @Override
    public SessionEntity findById(String groupId) {
        Document document = mongoDatabase.getCollection("sessionentities").find(Filters.eq("groupId", groupId)).first();
        return document != null ? convertDocumentToEntity((Document)document.get("sessionEntity")) : null;
    }

    @Override
    public SessionEntity save(SessionEntity sessionEntity, String groupId) {

        System.out.println("MongoDB is used");
        Document document = convertEntityToDocument(sessionEntity);
        Document existingDocument = mongoDatabase.getCollection("sessionentities").find(Filters.eq("groupId", groupId)).first();

        if (existingDocument != null) {
//            (UpdateOptions) Updates.set("lastAccessed", Instant.now())
            mongoDatabase.getCollection("sessionentities").updateOne(Filters.eq("groupId", groupId), Updates.set("sessionEntity", document));
        } else {
            // Create a new document
            Document newDocument = new Document("groupId", groupId);
            newDocument.put("sessionEntity", document);
            mongoDatabase.getCollection("sessionentities").insertOne(newDocument);
        }
        return sessionEntity;
    }

    @Override
    public void delete(String groupId, String name) {
        try {
            // Find the existing document
            Document existingDocument = mongoDatabase.getCollection("sessionentities")
                    .find(Filters.eq("groupId", groupId)).first();

            if (existingDocument != null) {
                // Convert the document to a SessionEntity
                SessionEntity sessionEntity = convertDocumentToEntity((Document) existingDocument.get("sessionEntity"));

                // Remove the player from the entity
                List<Player> players = sessionEntity.getPlayers();
                players.removeIf(player -> player.getName().equals(name));

                // If the entity has no players left, delete the entire entity
                if (players.isEmpty()) {
                    mongoDatabase.getCollection("sessionentities").deleteOne(Filters.eq("groupId", groupId));
                    System.out.println("Entity deleted successfully");
                } else {
                    // Update the entity with the remaining players
                    Document updatedDocument = convertEntityToDocument(sessionEntity);
                    mongoDatabase.getCollection("sessionentities")
                            .updateOne(Filters.eq("groupId", groupId), Updates.set("sessionEntity", updatedDocument));
                    System.out.println("Player removed successfully");
                }
            } else {
                System.out.println("Entity not found");
            }
        } catch (Exception e) {
            System.out.println("Error deleting player: " + e.getMessage());
        }
    }

    private Document convertEntityToDocument(SessionEntity entity) {
        Document document = new Document();
        List<Player> players = entity.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i) != null) {
                document.put("player_" + i + "_name", players.get(i).getName());
                document.put("player_"+ i + "_rowsCompleted", players.get(i).getRowsCompleted());
                Map<String, String> playerData = players.get(i).getData();
                if (playerData != null) {
                    for (Map.Entry<String, String> entry : playerData.entrySet()) {
                        document.put("player_" + i + "_data_" + entry.getKey(), entry.getValue());
                    }
                }
            }
        }
        return document;
    }

    private SessionEntity convertDocumentToEntity(Document document) {
        SessionEntity entity = SessionEntity.builder().build();
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < 2; i++){
            if (document.containsKey("player_" + i + "_name")) {
                String playerName = document.getString("player_" + i + "_name");
                String rowsCompleted = document.getString("player_"+ i + "_rowsCompleted");
                Map<String, String> playerData = new HashMap<>();
                for (String key : document.keySet()) {
                    if (key.startsWith("player_" + i + "_data_")) {
                        String dataKey = key.replace("player_" + i + "_data_", "");
                        String dataValue = document.getString(key);
                        playerData.put(dataKey, dataValue);
                    }
                }
                Player player = new Player();
                player.setName(playerName);
                player.setRowsCompleted(rowsCompleted);
                player.setData(playerData);
                players.add(player);
            }
        }
        entity.setPlayers(players);
        return entity;
    }
}
