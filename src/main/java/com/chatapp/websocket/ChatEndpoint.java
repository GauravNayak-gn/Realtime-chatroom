package com.chatapp.websocket;

import com.chatapp.dao.MessageDao;
import com.chatapp.exception.InvalidMessageException;
import com.chatapp.model.Message;
import com.google.gson.Gson;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.*;
import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerEndpoint;
import jakarta.websocket.server.ServerEndpointConfig;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint(value = "/chat", configurator = ChatEndpoint.HttpSessionConfigurator.class)
public class ChatEndpoint {
    private static final Map<String, Session> activeSessions = new ConcurrentHashMap<>();
    private final MessageDao messageDao = new MessageDao();
    private final Gson gson = new Gson();

    public static class HttpSessionConfigurator extends ServerEndpointConfig.Configurator {
        @Override
        public void modifyHandshake(ServerEndpointConfig config, HandshakeRequest request, HandshakeResponse response) {
            HttpSession httpSession = (HttpSession) request.getHttpSession();
            if (httpSession != null) {
                config.getUserProperties().put("username", httpSession.getAttribute("username"));
            }
        }
    }

    @OnOpen
    public void onOpen(Session session, EndpointConfig config) {
        String username = (String) config.getUserProperties().get("username");
        if (username == null) {
            try {
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Unauthorized"));
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }
        session.getUserProperties().put("username", username);
        activeSessions.put(username, session);
        System.out.println("WebSocket connection opened for user: " + username);
    }

    @OnMessage
    public void onMessage(String text, Session session) {
        String username = (String) session.getUserProperties().get("username");
        if (username == null) {
            sendError(session, "Unauthorized session.");
            return;
        }

        try {
            if (text == null || text.trim().isEmpty()) {
                throw new InvalidMessageException("Message cannot be empty.");
            }
            if (text.length() > 500) {
                throw new InvalidMessageException("Message is too long (limit is 500 characters).");
            }

            Message message = new Message(0, username, text.trim(), null);
            messageDao.saveMessage(message);

            // Construct timestamp for client display
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            message.setTimestamp(sdf.format(new java.util.Date()));

            broadcast(message);

        } catch (InvalidMessageException e) {
            sendError(session, e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            sendError(session, "Failed to process message: " + e.getMessage());
        }
    }

    @OnClose
    public void onClose(Session session) {
        String username = (String) session.getUserProperties().get("username");
        if (username != null) {
            activeSessions.remove(username);
            System.out.println("WebSocket connection closed for user: " + username);
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        System.err.println("WebSocket error for session: " + session.getId());
        throwable.printStackTrace();
    }

    private void broadcast(Message message) {
        String jsonMessage = gson.toJson(message);
        activeSessions.values().forEach(session -> {
            if (session.isOpen()) {
                session.getAsyncRemote().sendText(jsonMessage);
            }
        });
    }

    private void sendError(Session session, String errorMessage) {
        try {
            if (session.isOpen()) {
                Map<String, String> errorMap = Map.of("error", errorMessage);
                session.getBasicRemote().sendText(gson.toJson(errorMap));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
