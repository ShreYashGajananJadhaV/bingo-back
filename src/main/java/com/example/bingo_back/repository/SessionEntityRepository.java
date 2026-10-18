package com.example.bingo_back.repository;

import com.example.bingo_back.entity.SessionEntity;

import java.util.List;


public interface SessionEntityRepository {

    List<SessionEntity> findAll();
    SessionEntity findById(String id);

    SessionEntity save(SessionEntity sessionEntity, String groupId);

    void delete(String groupId, String name);
}
