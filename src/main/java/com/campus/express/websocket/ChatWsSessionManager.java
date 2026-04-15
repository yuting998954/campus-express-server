package com.campus.express.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class ChatWsSessionManager {
    private final Map<String, WebSocketSession> sessionMap = new ConcurrentHashMap<>();
    private final Map<Long, Set<String>> orderSessions = new ConcurrentHashMap<>();
    private final Map<Long, Set<String>> userSessions = new ConcurrentHashMap<>();

    public void addSession(Long orderId, Long userId, WebSocketSession session) {
        String sid = session.getId();
        sessionMap.put(sid, session);
        orderSessions.computeIfAbsent(orderId, k -> ConcurrentHashMap.newKeySet()).add(sid);
        userSessions.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(sid);
    }

    public void removeSession(Long orderId, Long userId, WebSocketSession session) {
        String sid = session.getId();
        sessionMap.remove(sid);
        Set<String> orderSet = orderSessions.get(orderId);
        if (orderSet != null) {
            orderSet.remove(sid);
        }
        Set<String> userSet = userSessions.get(userId);
        if (userSet != null) {
            userSet.remove(sid);
        }
    }

    public void sendToOrder(Long orderId, String message) {
        Set<String> sessionIds = orderSessions.get(orderId);
        if (sessionIds == null || sessionIds.isEmpty()) {
            return;
        }
        for (String sid : sessionIds) {
            send(sessionMap.get(sid), message);
        }
    }

    public void sendToUser(Long userId, String message) {
        Set<String> sessionIds = userSessions.get(userId);
        if (sessionIds == null || sessionIds.isEmpty()) {
            return;
        }
        for (String sid : sessionIds) {
            send(sessionMap.get(sid), message);
        }
    }

    private void send(WebSocketSession session, String message) {
        if (session == null || !session.isOpen()) {
            return;
        }
        try {
            session.sendMessage(new TextMessage(message));
        } catch (IOException e) {
            log.warn("websocket发送失败: {}", e.getMessage());
        }
    }
}
