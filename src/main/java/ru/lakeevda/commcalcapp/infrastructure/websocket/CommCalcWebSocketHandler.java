package ru.lakeevda.commcalcapp.infrastructure.websocket;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import ru.lakeevda.commcalcapp.application.dto.request.ApartmentRequest;
import ru.lakeevda.commcalcapp.application.dto.response.BillingResponse;
import ru.lakeevda.commcalcapp.application.dto.response.ErrorResponse;
import ru.lakeevda.commcalcapp.application.port.in.usecase.BillingUseCase;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * WebSocket-обработчик для расчёта начислений по лицевым счётам.
 * Принимает JSON-запросы, валидирует их и передаёт use-case, возвращает ответы или ошибки в формате JSON.
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
@Component
@RequiredArgsConstructor
public class CommCalcWebSocketHandler extends TextWebSocketHandler {

    private static final Pattern PERIOD_PATTERN = Pattern.compile("^\\d{4}-\\d{2}$");

    private final BillingUseCase billingUseCase;
    private final ObjectMapper objectMapper;

    /**
     * Обработчик входящего текстового сообщения через WebSocket.
     * Десериализует JSON, валидирует запрос, передаёт use-case и возвращает результат или ошибку.
     *
     * @param session текущая WebSocket-сессия
     * @param message текст сообщения с JSON-запросом
     * @throws Exception при ошибке десериализации, валидации или работы use-case
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        try {
            ApartmentRequest request = objectMapper.readValue(payload, ApartmentRequest.class);
            validate(request);

            BillingResponse response = billingUseCase.calculate(request);
            send(session, response);
        } catch (Exception e) {
            send(session, new ErrorResponse(resolveMessage(e)));
        }
    }

    /** Валидирует поля запроса на обязательность и корректность формата периодов. */
    private void validate(ApartmentRequest request) {
        List<String> errors = new ArrayList<>();
        validateRequired(errors, "accountNumber", request.accountNumber());
        validatePeriod(errors, "startPeriod", request.startPeriod());
        validatePeriod(errors, "endPeriod", request.endPeriod());

        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(
                    "Ошибка валидации запроса - " + String.join("; ", errors));
        }
    }

    /** Проверяет поле на пустоту. */
    private void validateRequired(List<String> errors, String field, String value) {
        if (value == null || value.isBlank()) {
            errors.add(field + ": " + field + " обязателен");
        }
    }

    /** Проверяет поле на пустоту и соответствие паттерну yyyy-MM. */
    private void validatePeriod(List<String> errors, String field, String value) {
        if (value == null || value.isBlank()) {
            errors.add(field + ": " + field + " обязателен");
        } else if (!PERIOD_PATTERN.matcher(value).matches()) {
            errors.add(field + ": " + field + " должен быть в формате yyyy-MM");
        }
    }

    /** Формирует пользовательское сообщение из сообщения об ошибке. */
    private String resolveMessage(Exception e) {
        String message = e.getMessage();
        return (message == null || message.isBlank()) ? e.getClass().getSimpleName() : message;
    }

    /** Отправляет текстовый ответ клиенту через WebSocket-сессию в виде JSON. */
    private void send(WebSocketSession session, Object body) throws Exception {
        String json = objectMapper.writeValueAsString(body);
        session.sendMessage(new TextMessage(json));
    }
}
