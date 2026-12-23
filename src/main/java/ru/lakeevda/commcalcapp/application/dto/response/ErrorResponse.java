package ru.lakeevda.commcalcapp.application.dto.response;

/**
 * Ответ сервису с описанием возникшей ошибки расчёта.
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
public record ErrorResponse(String error) {
}
