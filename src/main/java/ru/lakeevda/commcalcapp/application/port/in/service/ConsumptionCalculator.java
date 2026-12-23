package ru.lakeevda.commcalcapp.application.port.in.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Доменный порт для расчёта потребления по данным БД.
 * Интерфейс объединяет три операции: стоимость квартиры (Слиц), сумма квартир дома (Смкд) и общее потребление (Собщ).
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
public interface ConsumptionCalculator {

    /**
     * Рассчитывает стоимость потребления квартиры за период (Слиц).
     * Вызов SQL-функции calculate_private_consumption по UUID квартиры.
     */
    BigDecimal calculateSlice(String accountNumber, LocalDateTime start, LocalDateTime end);

    /**
     * Суммирует стоимость потребления всех квартир дома за период (Смкд).
     * Вызов SQL-функции sum_private_consumption_in_building по UUID дома.
     */
    BigDecimal calculateSumSlice(String buildingNumber, LocalDateTime start, LocalDateTime end);

    /**
     * Рассчитывает общую стоимость потребления общедомового счётчика за период (Собщ).
     * Вызов SQL-функции calculate_common_consumption по UUID дома.
     */
    BigDecimal calculateCommon(String buildingUuid, LocalDateTime start, LocalDateTime end);
}
