package ru.lakeevda.commcalcapp.application.dto.request;

/**
 * Входящий запрос на расчёт начислений по лицевому счёту за период.
 * Содержит UUID квартиры, начало и конец периода в формате yyyy-MM.
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
public record ApartmentRequest(
        String accountNumber,
        String startPeriod,
        String endPeriod
) {
}
