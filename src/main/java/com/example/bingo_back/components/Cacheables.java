package com.example.bingo_back.components;


import com.example.bingo_back.dto.SessionEntityTracker;
import com.example.bingo_back.entity.SessionEntity;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Component
@Getter
public class Cacheables {
    private final ConcurrentHashMap<String, ReentrantLock> groupIdLocks = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, SessionEntityTracker> tempCache = new ConcurrentHashMap<>();

}
