package com.sky.config;

import com.sky.constant.JwtClaimsConstant;
import com.sky.properties.JwtProperties;
import com.sky.utils.JwtUtil;
import com.sky.websocket.AdminOrderWebSocketHandler;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.WebUtils;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class AdminWebSocketConfiguration implements WebSocketConfigurer {

    private final AdminOrderWebSocketHandler handler;
    private final JwtProperties jwtProperties;

    @Value("${sky.websocket.admin-origin:http://localhost}")
    private String adminOrigin;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, "/ws/*")
                .setAllowedOrigins(adminOrigin)
                .addInterceptors(new HandshakeInterceptor() {
                    @Override
                    public boolean beforeHandshake(
                            ServerHttpRequest request, ServerHttpResponse response,
                            WebSocketHandler handler, Map<String, Object> attributes) {
                        if (!adminOrigin.equals(request.getHeaders().getOrigin())) {
                            response.setStatusCode(HttpStatus.FORBIDDEN);
                            return false;
                        }

                        HttpServletRequest servletRequest =
                                ((ServletServerHttpRequest) request).getServletRequest();
                        Cookie cookie = WebUtils.getCookie(
                                servletRequest, jwtProperties.getAdminTokenName());

                        if (isAdmin(cookie)) {
                            return true;
                        }

                        response.setStatusCode(HttpStatus.UNAUTHORIZED);
                        return false;
                    }

                    @Override
                    public void afterHandshake(
                            ServerHttpRequest request, ServerHttpResponse response,
                            WebSocketHandler handler, Exception exception) {
                    }
                });
    }

    private boolean isAdmin(Cookie cookie) {
        if (cookie == null) {
            return false;
        }

        try {
            Claims claims = JwtUtil.parseJWT(
                    jwtProperties.getAdminSecretKey(), cookie.getValue());
            return claims.get(JwtClaimsConstant.EMP_ID) != null;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }
}
