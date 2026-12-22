package ru.lakeevda.commcalcapp.application.dto.response;

import java.math.BigDecimal;

/**
 * Ответ сервису с результатами расчёта начислений по лицевому счёту за период.
 * Содержит UUID квартиры, адрес и сумму начислений (Слиц + РСкв).
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
public record BillingResponse(
        String accountNumber,
        String address,
        BigDecimal totalAmount
) {
}
