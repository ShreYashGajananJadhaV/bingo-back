package com.example.bingo_back.repository.dbrepos;

import com.example.bingo_back.entity.SessionEntity;
import com.example.bingo_back.repository.SessionEntityRepository;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;


@Profile("prod")
public class FirebaseRepository implements SessionEntityRepository {


    private final Firestore fireStore;

    public FirebaseRepository(Firestore client) {
        this.fireStore = client;
    }

    @Override
    public List<SessionEntity> findAll() {
        return null;
    }

    @Override
    public SessionEntity findById(String groupId) {
        SessionEntity sessionEntity = null;
        try {
            DocumentReference documentReference = fireStore.collection("sessionentities").document(groupId);
            ApiFuture<DocumentSnapshot> documentSnapshot = documentReference.get();
            DocumentSnapshot snapshot = documentSnapshot.get();
            if (snapshot.exists()) {
                sessionEntity = snapshot.toObject(SessionEntity.class);
            }
        } catch (Exception e) {
            System.out.println("Error fetching session entities: " + e.getMessage());
        }
        return sessionEntity;
    }

    @Override
    public SessionEntity save(SessionEntity entity, String groupId) {
        try {
            ApiFuture<Boolean> transactions = fireStore.runTransaction(transaction -> {
                DocumentReference documentReference = fireStore.collection("sessionentities").document(groupId);

                    ApiFuture<WriteResult> writeResult = documentReference.set(entity, SetOptions.merge());
                    WriteResult result = writeResult.get();
                    System.out.println("Document updated successfully");
                    return true;

            });
            transactions.get();
        } catch (ExecutionException e) {
            System.out.println("Transaction failed while execution: " + e.getMessage());
            // Retry the transaction
            // ...
        } catch (InterruptedException e) {
            System.out.println("Document saving interrupted: " + e.getMessage());
            // Handle document not found error
        } catch (CancellationException e) {
            System.out.println("Document writing cancelled: " + e.getMessage());
        }
        return entity;
    }

    @Override
    public void delete(String groupId, String name) {
        try {
            ApiFuture<Void> transactionFuture = fireStore.runTransaction(transaction -> {
                DocumentReference documentReference = fireStore.collection("sessionentities").document(groupId);
                DocumentSnapshot snapshot = transaction.get(documentReference).get();

                if (snapshot.exists()) {
                    SessionEntity sessionEntity = snapshot.toObject(SessionEntity.class);

                    // Remove the player from the entity
                    sessionEntity.getPlayers().removeIf(player -> player.getName().equals(name));

                    // If the entity has no players, delete the entity
                    if (sessionEntity.getPlayers().isEmpty()) {
                        transaction.delete(documentReference);
                        System.out.println("Entity deleted successfully");
                    } else {
                        // Update the entity with the removed player
                        transaction.set(documentReference, sessionEntity, SetOptions.merge());
                        System.out.println("Player removed successfully");
                    }
                } else {
                    System.out.println("Entity not found");
                }
                return null; // Return type must match the transaction's return type
            });

            // Wait for the transaction to complete
            transactionFuture.get();
        } catch (ExecutionException e) {
            System.out.println("Transaction failed during execution: " + e.getMessage());
        } catch (InterruptedException e) {
            System.out.println("Transaction interrupted: " + e.getMessage());
        } catch (CancellationException e) {
            System.out.println("Transaction cancelled: " + e.getMessage());
        }
    }


}
