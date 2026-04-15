package com.campus.express.websocket;

import com.campus.express.security.LoginUser;
import com.campus.express.security.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ChatWebSocketHandler extends TextWebSocketHandler {
    private static final String ATTR_ORDER_ID = "orderId";
    private static final String ATTR_USER_ID = "userId";

    private final TokenService tokenService;
    private final ChatWsSessionManager sessionManager;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        ConnParam param = parseAndValidate(session.getUri());
        String authorization = "Bearer " + param.token;
        LoginUser loginUser = tokenService.parseToken(authorization);
        if (loginUser == null || !loginUser.getUserId().equals(param.userId)) {
            session.close(CloseStatus.NOT_ACCEPTABLE.withReason("token无效或用户不匹配"));
            return;
        }
        session.getAttributes().put(ATTR_ORDER_ID, param.orderId);
        session.getAttributes().put(ATTR_USER_ID, param.userId);
        sessionManager.addSession(param.orderId, param.userId, session);
        session.sendMessage(new TextMessage("{\"type\":\"system\",\"message\":\"connect_success\"}"));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        Object orderObj = session.getAttributes().get(ATTR_ORDER_ID);
        if (!(orderObj instanceof Long)) {
            return;
        }
        Long orderId = (Long) orderObj;
        sessionManager.sendToOrder(orderId, message.getPayload());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Object orderObj = session.getAttributes().get(ATTR_ORDER_ID);
        Object userObj = session.getAttributes().get(ATTR_USER_ID);
        if (orderObj instanceof Long && userObj instanceof Long) {
            sessionManager.removeSession((Long) orderObj, (Long) userObj, session);
        }
    }

    private ConnParam parseAndValidate(URI uri) {
        if (uri == null || !StringUtils.hasText(uri.getQuery())) {
            throw new RuntimeException("缺少连接参数");
        }
        Map<String, String> query = parseQuery(uri.getQuery());
        String token = query.get("token");
        String orderId = query.get("orderId");
        String userId = query.get("userId");
        if (!StringUtils.hasText(token) || !StringUtils.hasText(orderId) || !StringUtils.hasText(userId)) {
            throw new RuntimeException("缺少连接参数");
        }
        ConnParam param = new ConnParam();
        param.token = token;
        param.orderId = Long.parseLong(orderId);
        param.userId = Long.parseLong(userId);
        return param;
    }

    private Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> map = new HashMap<>();
        String[] pairs = rawQuery.split("&");
        for (String p : pairs) {
            String[] kv = p.split("=", 2);
            if (kv.length == 2) {
                map.put(kv[0], kv[1]);
            }
        }
        return map;
    }

    private static class ConnParam {
        private String token;
        private Long orderId;
        private Long userId;
    }
}
