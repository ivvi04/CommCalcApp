package ru.lakeevda.commcalcapp.application.port.in.usecase;

import ru.lakeevda.commcalcapp.application.dto.request.ApartmentRequest;
import ru.lakeevda.commcalcapp.application.dto.response.BillingResponse;

/**
 * Доменный порт для сценария расчёта начислений по лицевому счёту.
 * Интерфейс определяет операцию расчёта без привязки к реализации сервисного слоя.
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
public interface BillingUseCase {

    /**
     * Рассчитывает сумму начислений по лицевому счёту за указанный период.
     * Результат включает стоимость индивидуального потребления и долю общедомовых начислений.
     */
    BillingResponse calculate(ApartmentRequest request);
}
