package ru.lakeevda.commcalcapp.infrastructure.adapter.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import ru.lakeevda.commcalcapp.application.port.in.service.ConsumptionCalculator;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Инфраструктурный адаптер доменного порта ConsumptionCalculator.
 * Реализует расчётные операции через вызов SQL-функций PostgreSQL (JdbcTemplate).
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
@Component
@RequiredArgsConstructor
public class ConsumptionCalculatorImpl implements ConsumptionCalculator {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Вызывает SQL-функцию calculate_consumption для расчёта стоимости потребления квартиры или общедомового потребления за период.
     *
     * @param accountNumber UUID лицевого счёта квартиры или дома
     * @param start начало периода (включительно)
     * @param end начало месяца, следующего за периодом (эксклюзивная граница)
     * @return стоимость потребления квартиры или общедомового потребления в рублях
     */
    @Override
    public BigDecimal calculateCost(String accountNumber, LocalDateTime start, LocalDateTime end) {
        return jdbcTemplate.queryForObject(
                "SELECT testrsch.calculate_consumption(?, ?, ?)",
                BigDecimal.class,
                accountNumber,
                Timestamp.valueOf(start),
                Timestamp.valueOf(end)
        );
    }

    /**
     * Вызывает SQL-функцию sum_consumption_in_building для суммирования потребления всех квартир дома.
     *
     * @param buildingNumber UUID дома
     * @param start начало периода (включительно)
     * @param end начало месяца, следующего за периодом (эксклюзивная граница)
     * @return сумма стоимостей потребления всех квартир дома в рублях
     */
    @Override
    public BigDecimal calculateSumSlice(String buildingNumber, LocalDateTime start, LocalDateTime end) {
        return jdbcTemplate.queryForObject(
                "SELECT testrsch.sum_consumption_in_building(?, ?, ?)",
                BigDecimal.class,
                buildingNumber,
                Timestamp.valueOf(start),
                Timestamp.valueOf(end)
        );
    }
}
