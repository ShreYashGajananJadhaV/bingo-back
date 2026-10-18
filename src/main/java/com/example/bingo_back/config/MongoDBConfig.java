package com.example.bingo_back.config;
import com.example.bingo_back.repository.SessionEntityRepository;
import com.example.bingo_back.repository.dbrepos.MongoRepository;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import javax.annotation.PreDestroy;


@Configuration
@Profile("dev")
public class MongoDBConfig {

    @Value("mongodb://localhost:27017/BingoDB")
    private String mongoUri;

    private MongoDatabase mongoDB;
    @Bean
    public MongoClient mongoClient() {
        return MongoClients.create(mongoUri);
    }

    @Bean
    public MongoDatabase mongoDatabase() {
        this.mongoDB = mongoClient().getDatabase("bingo-db");
        return mongoDB;
    }


    @Bean
    public SessionEntityRepository userRepository(){
        return new MongoRepository(mongoDatabase());
    }

    @PreDestroy
    public void dropDatabase() {
        System.out.println("I am in drp mechanicsm--------------------------");
        if (mongoDB != null) {
            mongoDB.getCollection("sessionentities").drop();
        }
    }

}
