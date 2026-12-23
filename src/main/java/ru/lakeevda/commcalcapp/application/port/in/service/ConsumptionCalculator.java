package ru.lakeevda.commcalcapp.application.port.in.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Порт для расчёта потребления по данным БД.
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
public interface ConsumptionCalculator {

    /**
     * Рассчитывает стоимость потребления квартиры или общедомового счётчика за период (Слиц).
     * Вызов SQL-функции calculate_consumption по UUID квартиры.
     */
    BigDecimal calculateCost(String accountNumber, LocalDateTime start, LocalDateTime end);

    /**
     * Суммирует стоимость потребления всех квартир дома за период (Смкд).
     * Вызов SQL-функции sum_consumption_in_building по UUID дома.
     */
    BigDecimal calculateSumSlice(String buildingNumber, LocalDateTime start, LocalDateTime end);
}
