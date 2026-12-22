package ru.lakeevda.commcalcapp.infrastructure.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import ru.lakeevda.commcalcapp.infrastructure.websocket.CommCalcWebSocketHandler;

/**
 * Конфигурация WebSocket-обработчика.
 * Регистрирует обработчик CommCalcWebSocketHandler по пути /ws/comm-calc и разрешает подключения с localhost:8080.
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final CommCalcWebSocketHandler commCalcWebSocketHandler;

    /** Регистрирует WebSocket-обработчик для расчёта начислений по лицевым счёткам. */
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(commCalcWebSocketHandler, "/ws/comm-calc")
                .setAllowedOrigins("http://localhost:8080");
    }
}
