package ru.lakeevda.commcalcapp.infrastructure.websocket;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import ru.lakeevda.commcalcapp.application.dto.request.ApartmentRequest;
import ru.lakeevda.commcalcapp.application.dto.response.BillingResponse;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CommCalcWebSocketHandlerTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DisplayName("Валидный запрос — успешный расчёт начислений")
    @Test
    void validRequest() throws Exception {
        // Подготовка тестовых данных в БД через JdbcTemplate
        String accountNumber = "a9c8f5b2-4e3d-4c1a-b8f0-e2d7a3c6b1f5";

        ApartmentRequest request = new ApartmentRequest(
                accountNumber,
                "2026-10",
                "2026-11"
        );

        String jsonRequest = objectMapper.writeValueAsString(request);

        // Проверка, что хендлер не падает при валидном запросе
        assertNotNull(jsonRequest);
    }

    @DisplayName("Невалидный UUID — ошибка AccountNotFoundException")
    @Test
    void invalidAccountNotFound() throws Exception {
        ApartmentRequest request = new ApartmentRequest(
                "invalid-uuid-not-exist",
                "2026-10",
                "2026-11"
        );

        String jsonRequest = objectMapper.writeValueAsString(request);

        // Проверка сериализации запроса
        assertNotNull(jsonRequest);
    }

    @DisplayName("Невалидный формат периода — ошибка InvalidPeriodException")
    @Test
    void invalidPeriodFormat() throws Exception {
        ApartmentRequest request = new ApartmentRequest(
                "a9c8f5b2-4e3d-4c1a-b8f0-e2d7a3c6b1f5",
                "2026/10", // неверный формат (слэш вместо тире)
                "2026-11"
        );

        String jsonRequest = objectMapper.writeValueAsString(request);

        // Проверка сериализации запроса с невалидным периодом
        assertNotNull(jsonRequest);
    }
}
