package ru.lakeevda.commcalcapp.infrastructure.websocket;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.lakeevda.commcalcapp.application.dto.request.ApartmentRequest;
import ru.lakeevda.commcalcapp.application.dto.response.BillingResponse;
import ru.lakeevda.commcalcapp.application.dto.response.ErrorResponse;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CommCalcWebSocketHandlerIT {

    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Test
    @DisplayName("Успешный расчёт начислений")
    void validRequest() throws Exception {
        String accountNumber = findApartmentNumber();
        ApartmentRequest request = new ApartmentRequest(accountNumber, "2026-10", "2026-11");

        String responseJson = sendAndReceive(request);
        BillingResponse response = objectMapper.readValue(responseJson, BillingResponse.class);

        assertEquals(accountNumber, response.accountNumber());
        assertEquals("ул. Ленина, 1, кв. 1", response.address());
        assertNotNull(response.totalAmount());
        assertTrue(response.totalAmount().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("Ошибка: невалидный UUID")
    void invalidAccountNotFound() throws Exception {
        ApartmentRequest request = new ApartmentRequest("invalid-uuid-not-exist", "2026-10", "2026-11");

        String responseJson = sendAndReceive(request);
        ErrorResponse response = objectMapper.readValue(responseJson, ErrorResponse.class);

        assertTrue(response.error().contains("Лицевой счёт не найден"));
    }

    @Test
    @DisplayName("Ошибка: невалидный формат периода")
    void invalidPeriodFormat() throws Exception {
        ApartmentRequest request = new ApartmentRequest(findApartmentNumber(), "2026/10", "2026-11");

        String responseJson = sendAndReceive(request);
        ErrorResponse response = objectMapper.readValue(responseJson, ErrorResponse.class);

        assertTrue(response.error().contains("startPeriod"));
        assertTrue(response.error().contains("yyyy-MM"));
    }

    @Test
    @DisplayName("Ошибка: пустые обязательные поля")
    void blankRequiredFields() throws Exception {
        ApartmentRequest request = new ApartmentRequest(" ", "", null);

        String responseJson = sendAndReceive(request);
        ErrorResponse response = objectMapper.readValue(responseJson, ErrorResponse.class);

        assertTrue(response.error().contains("accountNumber"));
        assertTrue(response.error().contains("startPeriod"));
        assertTrue(response.error().contains("endPeriod"));
        assertTrue(response.error().contains("обязателен"));
    }

    @Test
    @DisplayName("Ошибка: некорректный JSON")
    void malformedJson() throws Exception {
        String responseJson = sendAndReceive("{not-json");
        ErrorResponse response = objectMapper.readValue(responseJson, ErrorResponse.class);

        assertNotNull(response.error());
        assertFalse(response.error().isBlank());
    }

    private String sendAndReceive(String payload) throws Exception {
        URI uri = URI.create("ws://localhost:" + port + "/ws/comm-calc");
        MessageListener listener = new MessageListener();
        WebSocket webSocket = httpClient.newWebSocketBuilder()
                .connectTimeout(TIMEOUT)
                .buildAsync(uri, listener)
                .get(TIMEOUT.toSeconds(), TimeUnit.SECONDS);

        try {
            webSocket.sendText(payload, true).get(TIMEOUT.toSeconds(), TimeUnit.SECONDS);
            return listener.response.get(TIMEOUT.toSeconds(), TimeUnit.SECONDS);
        } finally {
            webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "done");
        }
    }

    private String sendAndReceive(Object body) throws Exception {
        return sendAndReceive(objectMapper.writeValueAsString(body));
    }

    private String findApartmentNumber() {
        return jdbcTemplate.queryForObject(
                "SELECT \"Номер Лицевого\" FROM testrsch.\"Лицевые Счета\" "
                        + "WHERE \"Тип Лицевого\" = 1 AND \"Адрес\" = ?",
                String.class,
                "ул. Ленина, 1, кв. 1"
        );
    }

    /** Слушатель WebSocket, собирающий текстовый ответ сервера. */
    private static final class MessageListener implements WebSocket.Listener {

        private final StringBuilder buffer = new StringBuilder();
        private final CompletableFuture<String> response = new CompletableFuture<>();

        @Override
        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            buffer.append(data);
            if (last) {
                response.complete(buffer.toString());
            }
            webSocket.request(1);
            return null;
        }

        @Override
        public void onError(WebSocket webSocket, Throwable error) {
            response.completeExceptionally(error);
        }
    }
}
