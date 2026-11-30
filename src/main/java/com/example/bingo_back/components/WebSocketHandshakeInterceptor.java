package com.example.bingo_back.components;
import com.example.bingo_back.components.Cacheables;
import com.example.bingo_back.dto.SessionEntityTracker;
import com.example.bingo_back.entity.SessionEntity;
import com.example.bingo_back.game.Player;
import com.example.bingo_back.repository.SessionEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;


public class WebSocketHandshakeInterceptor implements HandshakeInterceptor {

    @Autowired
    private Cacheables cacheables;

    @Autowired
    private SessionEntityRepository sessionEntityRepository;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        System.out.println("I am in interceptor");

        Map<String, String> params_map = getGroupIDAndName(request);
        if (params_map.size() < 2)return false;

        String groupId = params_map.get("groupId");
        String name = params_map.get("user");

        //ReentrantLock lock = cacheables.getGroupIdLocks().computeIfAbsent(groupId, k -> new ReentrantLock(true));
        //lock.lock(); // block until the lock is available
        //System.out.println("LOCK IS BEING ACQUIRED BY "+name);
        //System.out.println(groupId + " " + name);

        SessionEntityTracker sessionEntitytracker = cacheables.getTempCache().getOrDefault(groupId, null);
        SessionEntity entity = sessionEntityRepository.findById(groupId);
        if ((entity != null && entity.getPlayers().size() == 2 && !entity.getPlayers().get(0).getName().equals(name) && !entity.getPlayers().get(1).getName().equals(name)) || (sessionEntitytracker != null && sessionEntitytracker.getSessionEntity() != null && sessionEntitytracker.getSessionEntity().getPlayers().size() == 2 && !sessionEntitytracker.getSessionEntity().getPlayers().get(0).getName().equals(name) && !sessionEntitytracker.getSessionEntity().getPlayers().get(1).getName().equals(name))) {
            //System.out.println(name +" is in forbiden response block");
            response.setStatusCode(HttpStatus.FORBIDDEN);
            response.getBody().write("Forbidden: Group ID already has two players connected.".getBytes());
            //lock.unlock();
            return false;
        }

        //System.out.println(name+" has surpassed the forbidden block");
        attributes.put("groupId", groupId);
        attributes.put("name", name);
        return  true;

    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception) {

        Map<String, String> params_map = getGroupIDAndName(request);

        String groupId = params_map.get("groupId");
        String name = params_map.get("user").trim();
        SessionEntityTracker sessionEntitytracker = cacheables.getTempCache().getOrDefault(groupId, null);
        System.out.println(name +" is in afterhandshake");
        if (sessionEntitytracker == null) {
            System.out.println("I am in afterhandshake and entity is null");
            sessionEntitytracker = SessionEntityTracker.builder().sessionEntity(SessionEntity.builder().build()).build();
            sessionEntitytracker.getSessionEntity().setPlayers(new ArrayList<>());
            Player player = new Player();
            player.setName(name);
            player.setRowsCompleted("0");
            sessionEntitytracker.getSessionEntity().getPlayers().add(player);
        } else {
            if (!sessionEntitytracker.getSessionEntity().getPlayers().get(0).getName().equals(name) && sessionEntitytracker.getSessionEntity().getPlayers().size() < 2){
                System.out.println("I am in afterhandshake and entity is NOT null");
                Player player = new Player();
                player.setName(name);
                player.setRowsCompleted("0");
                sessionEntitytracker.getSessionEntity().getPlayers().add(player);
            }
            else {
                System.out.println("I AM IN UPDAION OF TEMPCACHE FOR SECOND USER TO CONNECT");
                Player player = sessionEntitytracker.getSessionEntity().getPlayers().size() ==2 && sessionEntitytracker.getSessionEntity().getPlayers().get(1) == null? new Player(): sessionEntitytracker.getSessionEntity().getPlayers().get(1);
                player.setName(name);
                player.setRowsCompleted("0");
                sessionEntitytracker.getSessionEntity().getPlayers().set(1, player);
            }
        }
        sessionEntitytracker.setLastTime(System.currentTimeMillis());
        cacheables.getTempCache().put(groupId, sessionEntitytracker);

        //ReentrantLock lock = cacheables.getGroupIdLocks().get(groupId);
        System.out.println("LOCK IS BEEN REMOVED BY "+name);
        //lock.unlock();

    }



    Map<String, String> getGroupIDAndName(ServerHttpRequest request){

        URI uri = request.getURI();
        String query = uri.getQuery();

        Map<String, String> keyValuePairs = new HashMap<>();
        String[] pairs = query.split("&");

        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            keyValuePairs.put(keyValue[0], keyValue[1]);
        }

        System.out.println(keyValuePairs.get("groupId")); // Output: "Hello World"
        System.out.println(keyValuePairs.get("user")); // Output: "John Doe"


        return keyValuePairs;

    }


}
