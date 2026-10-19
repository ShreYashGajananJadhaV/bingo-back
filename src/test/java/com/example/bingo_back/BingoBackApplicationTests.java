package com.example.bingo_back;

import com.example.bingo_back.entity.SessionEntity;
import com.example.bingo_back.repository.SessionEntityRepository;
import com.google.cloud.firestore.Firestore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
class BingoBackApplicationTests {

	@Autowired
	private SessionEntityRepository repository;


	@Test
	void contextLoads() {
		assertThat(repository).isNotNull();
	}

	@Test
	void testFirestoreConnectionWithRealReadWrite() {
		String testGroupId = "test-connection-id-123";
		SessionEntity testEntity = new SessionEntity();
		testEntity.setPlayers(new ArrayList<>());

		SessionEntity savedEntity = repository.save(testEntity, testGroupId);
		assertThat(savedEntity).isNotNull();

		SessionEntity fetchedEntity = repository.findById(testGroupId);
		assertThat(fetchedEntity).isNotNull();

		repository.delete(testGroupId, "non-existent-player-to-trigger-cleanup");
	}

}
