package com.sky.websocket;

import com.alibaba.fastjson.JSONObject;
import com.sky.event.OrderPaidEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class AdminOrderWebSocketHandler extends TextWebSocketHandler {

    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.put(session.getId(),
                new ConcurrentWebSocketSessionDecorator(session, 5000, 64 * 1024));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session.getId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderPaid(OrderPaidEvent event) {
        broadcast(1, event.getOrderId(), "订单已支付");
    }

    public void sendOrderReminder(Long orderId) {
        broadcast(2, orderId, "订单 " + orderId + " 的顾客正在催单，请及时处理。");
    }

    private void broadcast(int type, Long orderId, String content) {
        JSONObject payload = new JSONObject();
        payload.put("type", type);
        payload.put("orderId", orderId);
        payload.put("content", content);

        TextMessage message = new TextMessage(payload.toJSONString());
        for (WebSocketSession session : sessions.values()) {
            if (!session.isOpen()) {
                sessions.remove(session.getId(), session);
                continue;
            }

            try {
                session.sendMessage(message);
            } catch (IOException | RuntimeException ex) {
                sessions.remove(session.getId(), session);
                log.warn("订单通知发送失败，type={}，orderId={}，sessionId={}", type, orderId, session.getId(), ex);
                try {
                    session.close(CloseStatus.SERVER_ERROR);
                } catch (IOException closeError) {
                    log.debug("关闭 WebSocket 连接失败，sessionId={}",
                            session.getId(), closeError);
                }
            }
        }
    }
}
