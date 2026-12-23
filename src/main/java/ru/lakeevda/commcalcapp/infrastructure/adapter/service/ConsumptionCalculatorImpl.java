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
     * Вызывает SQL-функцию calculate_private_consumption для расчёта стоимости потребления квартиры за период.
     *
     * @param accountNumber UUID лицевого счёта квартиры
     * @param start начало периода ( yyyy-MM )
     * @param end конец периода (yyyy-MM)
     * @return стоимость потребления квартиры в рублях
     */
    @Override
    public BigDecimal calculateSlice(String accountNumber, LocalDateTime start, LocalDateTime end) {
        return jdbcTemplate.queryForObject(
                "SELECT testrsch.calculate_private_consumption(?, ?, ?)",
                BigDecimal.class,
                accountNumber,
                Timestamp.valueOf(start),
                Timestamp.valueOf(end)
        );
    }

    /**
     * Вызывает SQL-функцию sum_private_consumption_in_building для суммирования потребления всех квартир дома.
     *
     * @param buildingNumber UUID дома
     * @param start начало периода ( yyyy-MM )
     * @param end конец периода (yyyy-MM)
     * @return сумма стоимостей потребления всех квартир дома в рублях
     */
    @Override
    public BigDecimal calculateSumSlice(String buildingNumber, LocalDateTime start, LocalDateTime end) {
        return jdbcTemplate.queryForObject(
                "SELECT testrsch.sum_private_consumption_in_building(?, ?, ?)",
                BigDecimal.class,
                buildingNumber,
                Timestamp.valueOf(start),
                Timestamp.valueOf(end)
        );
    }

    /**
     * Вызывает SQL-функцию calculate_common_consumption для расчёта стоимости общедомового потребления.
     *
     * @param buildingUuid UUID дома (общедомового счётчика)
     * @param start начало периода ( yyyy-MM )
     * @param end конец периода (yyyy-MM)
     * @return стоимость общедомового потребления в рублях
     */
    @Override
    public BigDecimal calculateCommon(String buildingUuid, LocalDateTime start, LocalDateTime end) {
        return jdbcTemplate.queryForObject(
                "SELECT testrsch.calculate_common_consumption(?, ?, ?)",
                BigDecimal.class,
                buildingUuid,
                Timestamp.valueOf(start),
                Timestamp.valueOf(end)
        );
    }
}
