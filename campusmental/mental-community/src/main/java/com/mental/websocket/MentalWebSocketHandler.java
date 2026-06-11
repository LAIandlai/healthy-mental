package com.mental.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 在线连接管理：key = userId，value = WebSocketSession。
 * 前端连接：{@code ws://host:port/ws?token=xxx}
 */
@Component
public class MentalWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(MentalWebSocketHandler.class);

    private static final ConcurrentHashMap<Long, WebSocketSession> SESSIONS = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Long userId = (Long) session.getAttributes().get(WebSocketAuthHandshakeInterceptor.ATTR_USER_ID);
        if (userId == null) {
            session.close(CloseStatus.NOT_ACCEPTABLE.withReason("未授权"));
            return;
        }
        SESSIONS.put(userId, session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = (Long) session.getAttributes().get(WebSocketAuthHandshakeInterceptor.ATTR_USER_ID);
        if (userId != null) {
            SESSIONS.remove(userId, session);
        }
    }

    /**
     * 向指定在线用户推送文本消息（非在线则忽略）。
     */
    public void sendMessageToUser(Long userId, String message) {
        if (userId == null || message == null) {
            return;
        }
        WebSocketSession session = SESSIONS.get(userId);
        if (session == null || !session.isOpen()) {
            return;
        }
        synchronized (session) {
            try {
                session.sendMessage(new TextMessage(message));
            } catch (IOException e) {
                log.warn("WebSocket 推送失败 userId={}", userId, e);
                SESSIONS.remove(userId, session);
            }
        }
    }
}
