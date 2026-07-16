package com.example.authservice.service;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SessionManager {

    // sessionId → { userId, ruolo }
    private final Map<String, SessionData> sessions = new ConcurrentHashMap<>();

    public String createSession(Long userId, String role) {
        String sessionId = UUID.randomUUID().toString();
        sessions.put(sessionId, new SessionData(userId, role));
        return sessionId;
    }

    public SessionData getSession(String sessionId) {
        return sessions.get(sessionId);
    }

    public void invalidateSession(String sessionId) {
        sessions.remove(sessionId);
    }

    public boolean isValid(String sessionId) {
        return sessions.containsKey(sessionId);
    }

    public record SessionData(Long userId, String role) {}
}