package com.example.bingo_back.config;

import com.example.bingo_back.repository.SessionEntityRepository;
import com.example.bingo_back.repository.dbrepos.FirebaseRepository;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.FirestoreOptions;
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
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

@Configuration
@Profile("prod")
public class FireBaseConfig {


    @Bean
    public Firestore firestore() throws IOException {
        // Path to the service account JSON key file downloaded from Firebase Console
        FileInputStream serviceAccount = new FileInputStream("/var/secrets/serviceAccountKey.json");
        System.out.println("Inside Firestore bean creation " + serviceAccount.available());
        return FirestoreOptions.newBuilder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                .setProjectId("bingobase-cd3cb") // Replace with your exact project ID
                .build()
                .getService();
    }


    @Bean
    public SessionEntityRepository sessionEntityRepository() throws IOException {
        Firestore firestore = firestore();
        return new FirebaseRepository(firestore);
    }

}
