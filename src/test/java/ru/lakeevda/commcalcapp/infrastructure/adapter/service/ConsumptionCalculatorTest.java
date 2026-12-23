package ru.lakeevda.commcalcapp.infrastructure.adapter.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.lakeevda.commcalcapp.application.usecase.BillingUseCaseImpl;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ConsumptionCalculatorTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("Расчёт стоимости индивидуального потребления (Sлиц)")
    void calculatePrivateConsumptionSlice() {
        String accountNumber = "b81d4e02-95c3-4f7a-8e16-2d9a53cb0f41";
        LocalDateTime start = LocalDateTime.parse("2026-10-01T00:00:00");
        LocalDateTime end = LocalDateTime.parse("2026-10-31T23:59:59");

        BigDecimal result = jdbcTemplate.queryForObject(
                "SELECT testrsch.calculate_private_consumption(?, ?, ?)",
                BigDecimal.class,
                accountNumber,
                Timestamp.valueOf(start),
                Timestamp.valueOf(end)
        );

        assertNotNull(result);
        assertTrue(result.compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("Сумма стоимости потребления всех квартир дома")
    void sumPrivateConsumptionInBuilding() {
        String buildingUuid = "3f2a9c14-7b8e-4d51-9a2f-6c0e1d8b4a77";
        LocalDateTime start = LocalDateTime.parse("2026-10-01T00:00:00");
        LocalDateTime end = LocalDateTime.parse("2026-10-31T23:59:59");

        BigDecimal result = jdbcTemplate.queryForObject(
                "SELECT testrsch.sum_private_consumption_in_building(?, ?, ?)",
                BigDecimal.class,
                buildingUuid,
                Timestamp.valueOf(start),
                Timestamp.valueOf(end)
        );

        assertNotNull(result);
        assertTrue(result.compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("Расчёт стоимости общедомового потребления")
    void calculateCommonConsumption() {
        String buildingUuid = "3f2a9c14-7b8e-4d51-9a2f-6c0e1d8b4a77";
        LocalDateTime start = LocalDateTime.parse("2026-10-01T00:00:00");
        LocalDateTime end = LocalDateTime.parse("2026-10-31T23:59:59");

        BigDecimal result = jdbcTemplate.queryForObject(
                "SELECT testrsch.calculate_common_consumption(?, ?, ?)",
                BigDecimal.class,
                buildingUuid,
                Timestamp.valueOf(start),
                Timestamp.valueOf(end)
        );

        assertNotNull(result);
    }

    @Test
    @DisplayName("Ошибка — показания отсутствуют")
    void calculateWithMissingReadings() {
        String invalidUuid = "non-existent-uuid-123";
        
        assertThrows(Exception.class, () -> jdbcTemplate.queryForObject(
                "SELECT testrsch.calculate_private_consumption(?, ?, ?)",
                BigDecimal.class,
                invalidUuid,
                Timestamp.valueOf("2026-10-01"),
                Timestamp.valueOf("2026-10-31")
        ));
    }
}
