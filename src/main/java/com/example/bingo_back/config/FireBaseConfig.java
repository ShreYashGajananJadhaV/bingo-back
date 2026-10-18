package com.example.bingo_back.config;

import com.example.bingo_back.repository.SessionEntityRepository;
import com.example.bingo_back.repository.dbrepos.FirebaseRepository;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;

@Configuration
@Profile("prod")
public class FireBaseConfig {


    @PostConstruct // This forces Spring Boot to automatically run this method on startup
    public void initialization() {
        // Points to C:\var\secrets\ServiceAccountKey.json on Windows

        FileSystemResource resource = new FileSystemResource("/var/secrets/ServiceAccountKey.json");
        System.out.println("REsource exists " + resource.exists());
        try (InputStream inputStream = resource.getInputStream()) {
            GoogleCredentials credentials = GoogleCredentials.fromStream(inputStream);

            FirebaseOptions options = new FirebaseOptions.Builder()
                    .setCredentials(credentials)
                    .build();

            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
                System.out.println("Firebase initialized successfully from file system!");
            }
        } catch (Exception e) {
            System.err.println("Firebase failed to initialize. Make sure the file exists at C:\\var\\secrets\\ServiceAccountKey.json");
            e.printStackTrace();
        }
    }


    @Bean
    public SessionEntityRepository sessionEntityRepository(){
        Firestore firestore = FirestoreClient.getFirestore();
        return new FirebaseRepository(firestore);
    }

}
