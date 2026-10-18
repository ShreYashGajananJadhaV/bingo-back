package com.example.bingo_back.schedulers;


import com.example.bingo_back.components.Cacheables;
import com.example.bingo_back.dto.SessionEntityTracker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;


@Component
public class CacheClearer {

    @Autowired
    private Cacheables cacheables;
    @Scheduled(fixedRate = 3600000) // 3600000 milliseconds = 1 hr
    public void clearCache() {
        for (Map.Entry<String, SessionEntityTracker> entry : cacheables.getTempCache().entrySet()){
            if (System.currentTimeMillis() - entry.getValue().getLastTime() > 60000){
                cacheables.getTempCache().remove(entry.getKey());
                System.out.println("FROM SCHEDULER---------- "+entry.getKey()+" HAS BEEN REMOVED");

            }
        }
        System.out.println("CURRENT SIZE OF CACHE IS "+cacheables.getTempCache().size());
    }

}
